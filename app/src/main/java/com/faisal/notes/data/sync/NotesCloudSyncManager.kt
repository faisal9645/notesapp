package com.faisal.notes.data.sync

import android.content.Context
import android.util.Log
import com.faisal.notes.data.auth.AuthUser
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.data.local.NotesPreferences
import com.faisal.notes.data.local.NotesRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

sealed interface SyncState {
    data object Idle : SyncState
    data object Syncing : SyncState
    data class Synced(val timestamp: Long) : SyncState
    data class Error(val message: String) : SyncState
}

class NotesCloudSyncManager(
    context: Context,
    private val repository: NotesRepository,
    private val preferences: NotesPreferences
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncLock = Mutex()

    private val firestore: FirebaseFirestore? by lazy {
        runCatching {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) FirebaseFirestore.getInstance() else null
        }.getOrNull()
    }

    private var activeUid: String? = null
    private var snapshotListener: ListenerRegistration? = null

    private val _syncState = MutableStateFlow<SyncState>(
        preferences.lastSyncedAt.value.takeIf { it > 0L }?.let { SyncState.Synced(it) } ?: SyncState.Idle
    )
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    fun startForUser(user: AuthUser?) {
        if (user == null) {
            stop()
            return
        }
        val db = firestore ?: return
        if (activeUid == user.uid && snapshotListener != null) return

        stop()
        activeUid = user.uid

        // Keep user profile metadata fresh (owner-only document).
        val now = System.currentTimeMillis()
        val profileData = mapOf(
            "displayName" to user.displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(200),
            "email" to user.email?.trim()?.takeIf { it.isNotEmpty() }?.take(320),
            "photoUrl" to user.photoUrl?.trim()?.takeIf { it.startsWith("http://") || it.startsWith("https://") }?.take(2048),
            "updatedAt" to now
        )
        db.collection(USERS_COLLECTION).document(user.uid)
            .set(profileData, SetOptions.merge())
            .addOnFailureListener { Log.w(TAG, "Profile metadata update skipped", it) }

        snapshotListener = db.collection(USERS_COLLECTION)
            .document(user.uid)
            .collection(NOTES_SUBCOLLECTION)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.w(TAG, "Realtime notes listener error", error)
                    _syncState.value = SyncState.Error("Sync paused: ${error.localizedMessage ?: "offline"}")
                    return@addSnapshotListener
                }
                val docs = snapshots?.documents ?: return@addSnapshotListener
                scope.launch {
                    val incoming = docs.mapNotNull { doc ->
                        doc.data?.let { NoteEntity.fromFirestoreMap(doc.id, it) }
                    }
                    if (incoming.isNotEmpty()) {
                        repository.applyRemoteNotes(incoming)
                    }
                    val ts = System.currentTimeMillis()
                    preferences.setLastSyncedAt(ts)
                    _syncState.value = SyncState.Synced(ts)
                }
            }

        scope.launch {
            syncNow(user.uid)
        }
    }

    fun stop() {
        snapshotListener?.remove()
        snapshotListener = null
        activeUid = null
        _syncState.value = SyncState.Idle
    }

    suspend fun syncNow(uid: String? = activeUid): Boolean = syncLock.withLock {
        val targetUid = uid ?: return@withLock false
        val db = firestore ?: run {
            _syncState.value = SyncState.Error("Firebase isn't configured.")
            return@withLock false
        }
        _syncState.value = SyncState.Syncing
        return@withLock try {
            val notesRef = db.collection(USERS_COLLECTION)
                .document(targetUid)
                .collection(NOTES_SUBCOLLECTION)

            // 1. Pull remote state first and merge using last-write-wins by updatedAt.
            val remoteSnap = notesRef.get().await()
            val remoteNotes = remoteSnap.documents.mapNotNull { doc ->
                doc.data?.let { NoteEntity.fromFirestoreMap(doc.id, it) }
            }
            if (remoteNotes.isNotEmpty()) {
                repository.applyRemoteNotes(remoteNotes)
            }

            // 2. Push any local dirty notes (offline edits, newly created guest notes, soft deletes).
            val dirtyNotes = repository.getDirtyNotes()
            if (dirtyNotes.isNotEmpty()) {
                dirtyNotes.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { note ->
                        batch.set(notesRef.document(note.id), note.toFirestoreMap())
                    }
                    batch.commit().await()
                    chunk.forEach { note ->
                        repository.markSynced(note.id, note.updatedAt)
                    }
                }
            }

            val ts = System.currentTimeMillis()
            db.collection(USERS_COLLECTION).document(targetUid)
                .set(mapOf("lastSyncedAt" to ts, "updatedAt" to ts), SetOptions.merge())
                .await()
            preferences.setLastSyncedAt(ts)
            _syncState.value = SyncState.Synced(ts)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Cloud sync failed", e)
            _syncState.value = SyncState.Error(e.localizedMessage ?: "Couldn't sync right now.")
            false
        }
    }

    fun pushNoteInBackground(noteId: String) {
        val uid = activeUid ?: return
        if (!preferences.autoSyncEnabled.value) return
        val db = firestore ?: return
        scope.launch {
            val note = repository.getNoteById(noteId) ?: return@launch
            try {
                db.collection(USERS_COLLECTION)
                    .document(uid)
                    .collection(NOTES_SUBCOLLECTION)
                    .document(note.id)
                    .set(note.toFirestoreMap())
                    .await()
                repository.markSynced(note.id, note.updatedAt)
                val ts = System.currentTimeMillis()
                preferences.setLastSyncedAt(ts)
                _syncState.value = SyncState.Synced(ts)
            } catch (e: Exception) {
                Log.w(TAG, "Deferred note sync for $noteId", e)
                _syncState.value = SyncState.Error("Offline — changes saved locally")
            }
        }
    }

    suspend fun deleteRemoteNotes(ids: List<String>) {
        val uid = activeUid ?: return
        val db = firestore ?: return
        if (ids.isEmpty()) return
        try {
            val notesRef = db.collection(USERS_COLLECTION)
                .document(uid)
                .collection(NOTES_SUBCOLLECTION)
            ids.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id -> batch.delete(notesRef.document(id)) }
                batch.commit().await()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not delete remote note docs", e)
        }
    }

    /**
     * Deletes every cloud note document and user metadata document for [uid]
     * as part of in-app account deletion (Play Store compliance).
     */
    suspend fun deleteAllCloudDataForUser(uid: String): Boolean {
        val db = firestore ?: return true
        return try {
            val userDoc = db.collection(USERS_COLLECTION).document(uid)
            val notesSnap = userDoc.collection(NOTES_SUBCOLLECTION).get().await()
            notesSnap.documents.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }
            userDoc.delete().await()
            stop()
            preferences.setLastSyncedAt(0L)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to wipe cloud data for account deletion", e)
            false
        }
    }

    companion object {
        private const val TAG = "NotesCloudSync"
        private const val USERS_COLLECTION = "users"
        private const val NOTES_SUBCOLLECTION = "notes"

        /**
         * Pure merge helper used by unit tests to verify conflict-free LWW semantics.
         */
        fun resolveConflict(local: NoteEntity, remote: NoteEntity): NoteEntity =
            if (remote.updatedAt > local.updatedAt) remote.copy(isDirty = false) else local

        @Volatile
        private var INSTANCE: NotesCloudSyncManager? = null

        fun getInstance(context: Context): NotesCloudSyncManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotesCloudSyncManager(
                    context = context,
                    repository = NotesRepository.getInstance(context),
                    preferences = NotesPreferences.getInstance(context)
                ).also { INSTANCE = it }
            }
        }
    }
}
