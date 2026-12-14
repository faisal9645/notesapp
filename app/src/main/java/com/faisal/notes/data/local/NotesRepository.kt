package com.faisal.notes.data.local

import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class NotesRepository(
    private val noteDao: NoteDao
) {
    val activeNotes: Flow<List<NoteEntity>> = noteDao.observeActiveNotes()
    val archivedNotes: Flow<List<NoteEntity>> = noteDao.observeArchivedNotes()
    val trashedNotes: Flow<List<NoteEntity>> = noteDao.observeTrashedNotes()

    suspend fun getNoteById(id: String): NoteEntity? = noteDao.getNoteById(id)

    suspend fun getDirtyNotes(): List<NoteEntity> = noteDao.getDirtyNotes()

    suspend fun saveNote(note: NoteEntity) {
        noteDao.insertNote(note.copy(isDirty = true))
    }

    suspend fun updateReminder(id: String, reminderTime: Long?) {
        noteDao.updateReminder(id, reminderTime)
    }

    suspend fun getUpcomingReminders(now: Long = System.currentTimeMillis()): List<NoteEntity> =
        noteDao.getUpcomingReminders(now)

    suspend fun togglePin(ids: List<String>, pinned: Boolean) {
        if (ids.isNotEmpty()) noteDao.setPinned(ids, pinned)
    }

    suspend fun setArchived(ids: List<String>, archived: Boolean) {
        if (ids.isNotEmpty()) noteDao.setArchived(ids, archived)
    }

    suspend fun setLocked(id: String, locked: Boolean) {
        noteDao.setLocked(id, locked)
    }

    suspend fun setColor(ids: List<String>, colorHex: String) {
        if (ids.isNotEmpty()) noteDao.setColor(ids, NoteEntity.normalizeColorHex(colorHex))
    }

    suspend fun moveToTrash(ids: List<String>): List<NoteEntity> {
        if (ids.isEmpty()) return emptyList()
        return noteDao.takeSnapshotAndTrash(ids)
    }

    suspend fun restoreFromTrash(ids: List<String>) {
        if (ids.isNotEmpty()) noteDao.restoreFromTrash(ids)
    }

    suspend fun restoreSnapshots(snapshots: List<NoteEntity>) {
        if (snapshots.isEmpty()) return
        val now = System.currentTimeMillis()
        snapshots.forEach { old ->
            noteDao.insertNote(old.copy(updatedAt = now, isDirty = true))
        }
    }

    suspend fun deletePermanently(ids: List<String>) {
        if (ids.isEmpty()) return
        ids.chunked(900).forEach { chunk ->
            noteDao.hardDeleteByIds(chunk)
        }
    }

    suspend fun getTrashedNotes(): List<NoteEntity> = noteDao.getTrashedNotes()

    suspend fun purgeExpiredTrash(now: Long = System.currentTimeMillis()): List<String> {
        val cutoff = now - NoteEntity.TRASH_RETENTION_MS
        val expired = noteDao.getExpiredTrashedNotes(cutoff)
        if (expired.isNotEmpty()) {
            val ids = expired.map { it.id }
            ids.chunked(900).forEach { noteDao.hardDeleteByIds(it) }
            return ids
        }
        return emptyList()
    }

    suspend fun updateChecklistItem(noteId: String, itemId: String, isDone: Boolean, moveDoneToBottom: Boolean) {
        noteDao.updateChecklistItem(noteId, itemId, isDone, moveDoneToBottom)
    }

    suspend fun duplicateNote(note: NoteEntity): NoteEntity {
        val now = System.currentTimeMillis()
        val copy = note.copy(
            id = UUID.randomUUID().toString(),
            title = if (note.title.isBlank()) "Untitled (Copy)" else "${note.title} (Copy)",
            isPinned = false,
            isArchived = false,
            isDeleted = false,
            deletedAt = null,
            reminderTime = null,
            createdAt = now,
            updatedAt = now,
            isDirty = true
        )
        noteDao.insertNote(copy)
        return copy
    }

    suspend fun markSynced(id: String, syncedUpdatedAt: Long) {
        noteDao.markSynced(id, syncedUpdatedAt)
    }

    suspend fun markAllDirty() {
        noteDao.markAllDirty()
    }

    suspend fun applyRemoteNotes(remoteNotes: List<NoteEntity>) {
        noteDao.applyRemoteNotes(remoteNotes)
    }

    companion object {
        @Volatile
        private var INSTANCE: NotesRepository? = null

        fun getInstance(context: Context): NotesRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotesRepository(AppNotesDatabase.getInstance(context).noteDao()).also {
                    INSTANCE = it
                }
            }
        }
    }
}
