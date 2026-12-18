package com.faisal.notes.ui.notes

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faisal.notes.NotesApplication
import com.faisal.notes.data.auth.AuthUser
import com.faisal.notes.data.auth.DeleteAccountResult
import com.faisal.notes.data.auth.GoogleAuthManager
import com.faisal.notes.data.auth.SignInResult
import com.faisal.notes.data.local.LocalNotesTransfer
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.data.local.NotesFontSize
import com.faisal.notes.data.local.NotesFontStyle
import com.faisal.notes.data.local.NotesPreferences
import com.faisal.notes.data.local.NotesRepository
import com.faisal.notes.data.local.NotesSortOrder
import com.faisal.notes.data.local.ThemeMode
import com.faisal.notes.data.sync.NotesCloudSyncManager
import com.faisal.notes.data.sync.SyncState
import com.faisal.notes.notifications.NoteReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray

enum class NotesDestination(val label: String) {
    NOTES("Notes"),
    REMINDERS("Reminders"),
    ARCHIVE("Archive"),
    TRASH("Trash")
}

data class NotesNotice(
    val message: String,
    val undoAction: (() -> Unit)? = null,
    val undoLabel: String = "Undo"
)

data class NotesUiState(
    val destination: NotesDestination = NotesDestination.NOTES,
    val notes: List<NoteEntity> = emptyList(),
    val isLoading: Boolean = true,
    val totalActiveCount: Int = 0,
    val archiveCount: Int = 0,
    val trashCount: Int = 0,
    val upcomingRemindersCount: Int = 0,
    val allTags: List<String> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = FILTER_ALL,
    val selectedTag: String? = null,
    val isGridView: Boolean = true,
    val sortOrder: NotesSortOrder = NotesSortOrder.RECENT,
    val compactCards: Boolean = false,
    val moveDoneToBottom: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val accentThemeId: String = "royal",
    val fontStyle: NotesFontStyle = NotesFontStyle.ROUNDED,
    val fontSize: NotesFontSize = NotesFontSize.DEFAULT,
    val remindersEnabled: Boolean = true,
    val appLockEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val autoSyncEnabled: Boolean = true,
    val defaultColorHex: String = "#FFFFFF",
    val defaultCategory: String = NoteEntity.DEFAULT_CATEGORY,
    val selectedIds: Set<String> = emptySet(),
    val isSelectionMode: Boolean = false,
    val notice: NotesNotice? = null,
    val authUser: AuthUser? = null,
    val syncState: SyncState = SyncState.Idle,
    val lastSyncedAt: Long = 0L,
    val isSigningIn: Boolean = false,
    val authError: String? = null,
    val hasCompletedOnboarding: Boolean = false,
    val isCloudConfigured: Boolean = false
) {
    companion object {
        const val FILTER_ALL = "All"
        const val FILTER_PINNED = "Pinned"
        const val FILTER_CHECKLISTS = "Checklists"
        const val FILTER_LOCKED = "Locked"
    }
}

private data class FilterQuery(
    val destination: NotesDestination,
    val query: String,
    val filter: String,
    val tag: String?,
    val sort: NotesSortOrder
)

private data class SourceLists(
    val active: List<NoteEntity>,
    val archived: List<NoteEntity>,
    val trashed: List<NoteEntity>
)

private data class FilteredLists(
    val source: SourceLists,
    val visible: List<NoteEntity>,
    val tags: List<String>,
    val remindersCount: Int
)

private data class AuthSyncSnapshot(
    val user: AuthUser?,
    val syncState: SyncState,
    val lastSyncedAt: Long,
    val isSigningIn: Boolean,
    val authError: String?
)

private data class PrefSnapshot(
    val isGridView: Boolean,
    val sortOrder: NotesSortOrder,
    val compactCards: Boolean,
    val moveDoneToBottom: Boolean,
    val themeMode: ThemeMode,
    val accentThemeId: String,
    val fontStyle: NotesFontStyle,
    val fontSize: NotesFontSize,
    val remindersEnabled: Boolean,
    val appLockEnabled: Boolean,
    val hapticsEnabled: Boolean,
    val autoSyncEnabled: Boolean,
    val defaultColorHex: String,
    val defaultCategory: String,
    val hasCompletedOnboarding: Boolean
)

@OptIn(FlowPreview::class)
class NotesViewModel(
    private val app: NotesApplication = NotesApplication.instance,
    private val repository: NotesRepository = app.repository,
    private val preferences: NotesPreferences = app.preferences,
    private val authManager: GoogleAuthManager = app.authManager,
    private val syncManager: NotesCloudSyncManager = app.syncManager
) : ViewModel() {

    private val saveLock = Mutex()

    private val _destination = MutableStateFlow(NotesDestination.NOTES)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(NotesUiState.FILTER_ALL)
    private val _selectedTag = MutableStateFlow<String?>(null)
    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    private val _isSelectionMode = MutableStateFlow(false)
    private val _notice = MutableStateFlow<NotesNotice?>(null)
    private val _isSigningIn = MutableStateFlow(false)
    private val _authError = MutableStateFlow<String?>(null)

    private val _debouncedQuery = _searchQuery.debounce { if (it.isBlank()) 0L else 120L }

    init {
        viewModelScope.launch {
            val expiredIds = repository.purgeExpiredTrash()
            if (expiredIds.isNotEmpty()) {
                syncManager.deleteRemoteNotes(expiredIds)
            }
            NoteReminderScheduler.rescheduleAll(app, repository)
        }
        viewModelScope.launch {
            authManager.currentUser.collect { user ->
                syncManager.startForUser(user)
            }
        }
    }

    private val filterFlow = combine(
        _destination,
        _debouncedQuery,
        _selectedFilter,
        _selectedTag,
        preferences.sortOrder
    ) { dest, query, filter, tag, sort ->
        FilterQuery(dest, query, filter, tag, sort)
    }

    private val sourceListsFlow = combine(
        repository.activeNotes,
        repository.archivedNotes,
        repository.trashedNotes
    ) { active, archived, trashed ->
        SourceLists(active, archived, trashed)
    }

    private val filteredFlow = combine(sourceListsFlow, filterFlow) { source, filter ->
        val visible = filterAndSort(source, filter)
        val tags = (source.active + source.archived)
            .flatMap { it.getTags() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
        val now = System.currentTimeMillis()
        val remindersCount = (source.active + source.archived).count { it.hasActiveReminder(now) }
        FilteredLists(source, visible, tags, remindersCount)
    }.flowOn(Dispatchers.Default)

    private val prefFlow = combine(
        combine(
            preferences.isGridView,
            preferences.sortOrder,
            preferences.compactCards,
            preferences.moveDoneToBottom
        ) { grid, sort, compact, moveDone -> listOf(grid, sort, compact, moveDone) },
        combine(
            preferences.themeMode,
            preferences.accentThemeId,
            preferences.fontStyle,
            preferences.fontSize
        ) { mode, accent, font, size -> listOf(mode, accent, font, size) },
        combine(
            preferences.remindersEnabled,
            preferences.appLockEnabled,
            preferences.hapticsEnabled,
            preferences.autoSyncEnabled
        ) { rem, lock, hap, sync -> listOf(rem, lock, hap, sync) },
        combine(
            preferences.defaultColorHex,
            preferences.defaultCategory,
            preferences.hasCompletedOnboarding
        ) { color, cat, onboard -> Triple(color, cat, onboard) }
    ) { p1, p2, p3, p4 ->
        PrefSnapshot(
            isGridView = p1[0] as Boolean,
            sortOrder = p1[1] as NotesSortOrder,
            compactCards = p1[2] as Boolean,
            moveDoneToBottom = p1[3] as Boolean,
            themeMode = p2[0] as ThemeMode,
            accentThemeId = p2[1] as String,
            fontStyle = p2[2] as NotesFontStyle,
            fontSize = p2[3] as NotesFontSize,
            remindersEnabled = p3[0] as Boolean,
            appLockEnabled = p3[1] as Boolean,
            hapticsEnabled = p3[2] as Boolean,
            autoSyncEnabled = p3[3] as Boolean,
            defaultColorHex = p4.first,
            defaultCategory = p4.second,
            hasCompletedOnboarding = p4.third
        )
    }

    private val authSyncFlow = combine(
        authManager.currentUser,
        syncManager.syncState,
        preferences.lastSyncedAt,
        _isSigningIn,
        _authError
    ) { user, state, lastSync, signingIn, err ->
        AuthSyncSnapshot(user, state, lastSync, signingIn, err)
    }

    private val selectionUiFlow = combine(
        _destination,
        _searchQuery,
        _selectedFilter,
        _selectedTag,
        combine(_selectedIds, _isSelectionMode, _notice) { ids, mode, note -> Triple(ids, mode, note) }
    ) { dest, query, filter, tag, sel ->
        listOf(dest, query, filter, tag, sel.first, sel.second, sel.third)
    }

    val uiState: StateFlow<NotesUiState> = combine(
        filteredFlow,
        prefFlow,
        authSyncFlow,
        selectionUiFlow
    ) { filtered, prefs, auth, ui ->
        @Suppress("UNCHECKED_CAST")
        val selectedIds = ui[4] as Set<String>
        val selectionMode = (ui[5] as Boolean) || selectedIds.isNotEmpty()
        NotesUiState(
            destination = ui[0] as NotesDestination,
            notes = filtered.visible,
            isLoading = false,
            totalActiveCount = filtered.source.active.size,
            archiveCount = filtered.source.archived.size,
            trashCount = filtered.source.trashed.size,
            upcomingRemindersCount = filtered.remindersCount,
            allTags = filtered.tags,
            searchQuery = ui[1] as String,
            selectedFilter = ui[2] as String,
            selectedTag = ui[3] as String?,
            isGridView = prefs.isGridView,
            sortOrder = prefs.sortOrder,
            compactCards = prefs.compactCards,
            moveDoneToBottom = prefs.moveDoneToBottom,
            themeMode = prefs.themeMode,
            accentThemeId = prefs.accentThemeId,
            fontStyle = prefs.fontStyle,
            fontSize = prefs.fontSize,
            remindersEnabled = prefs.remindersEnabled,
            appLockEnabled = prefs.appLockEnabled,
            hapticsEnabled = prefs.hapticsEnabled,
            autoSyncEnabled = prefs.autoSyncEnabled,
            defaultColorHex = prefs.defaultColorHex,
            defaultCategory = prefs.defaultCategory,
            selectedIds = selectedIds,
            isSelectionMode = selectionMode,
            notice = ui[6] as NotesNotice?,
            authUser = auth.user,
            syncState = auth.syncState,
            lastSyncedAt = auth.lastSyncedAt,
            isSigningIn = auth.isSigningIn,
            authError = auth.authError,
            hasCompletedOnboarding = prefs.hasCompletedOnboarding,
            isCloudConfigured = authManager.isConfigured
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState(isCloudConfigured = authManager.isConfigured)
    )

    private val _pendingDeleteAccountState = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _pendingDeleteAccountState.asStateFlow()

    fun setDestination(destination: NotesDestination) {
        _destination.value = destination
        clearSelection()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun setSelectedTag(tag: String?) {
        _selectedTag.value = if (_selectedTag.value.equals(tag, ignoreCase = true)) null else tag
    }

    fun toggleViewMode() = preferences.setGridView(!preferences.isGridView.value)
    fun setSortOrder(order: NotesSortOrder) = preferences.setSortOrder(order)
    fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)
    fun setAccentTheme(id: String) = preferences.setAccentTheme(id)
    fun setFontStyle(style: NotesFontStyle) = preferences.setFontStyle(style)
    fun setFontSize(size: NotesFontSize) = preferences.setFontSize(size)
    fun setCompactCards(enabled: Boolean) = preferences.setCompactCards(enabled)
    fun setMoveDoneToBottom(enabled: Boolean) = preferences.setMoveDoneToBottom(enabled)
    fun setRemindersEnabled(enabled: Boolean) = preferences.setRemindersEnabled(enabled)
    fun setAppLockEnabled(enabled: Boolean) = preferences.setAppLockEnabled(enabled)
    fun setHapticsEnabled(enabled: Boolean) = preferences.setHapticsEnabled(enabled)
    fun setAutoSyncEnabled(enabled: Boolean) {
        preferences.setAutoSyncEnabled(enabled)
        if (enabled && authManager.currentUser.value != null) syncNow()
    }

    fun continueOffline() {
        _authError.value = null
        preferences.setOnboardingCompleted(true)
    }

    fun signInWithGoogle(activity: Activity) {
        if (_isSigningIn.value) return
        viewModelScope.launch {
            _isSigningIn.value = true
            _authError.value = null
            try {
                when (val result = authManager.signInWithGoogle(activity)) {
                    is SignInResult.Success -> {
                        preferences.setOnboardingCompleted(true)
                        repository.markAllDirty()
                        syncManager.startForUser(result.user)
                        showMessage("Signed in as ${result.user.firstName}")
                    }
                    SignInResult.Cancelled -> Unit
                    is SignInResult.Error -> {
                        _authError.value = result.message
                        showMessage(result.message)
                    }
                }
            } finally {
                _isSigningIn.value = false
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            syncManager.stop()
            authManager.signOut()
            showMessage("Signed out. Your notes remain safe on this device.")
        }
    }

    fun deleteAccountAndCloudData(activity: Activity, onComplete: () -> Unit = {}) {
        val user = authManager.currentUser.value ?: return
        if (_pendingDeleteAccountState.value) return
        viewModelScope.launch {
            _pendingDeleteAccountState.value = true
            try {
                // Re-authenticate if Google Sign-In session is old so deletion succeeds cleanly.
                when (val result = authManager.deleteAuthUser()) {
                    DeleteAccountResult.RequiresRecentLogin -> {
                        val reauth = authManager.reauthenticateWithGoogle(activity)
                        if (reauth !is SignInResult.Success) {
                            showMessage("Please confirm your Google account to finish deleting.")
                            return@launch
                        }
                        val wiped = syncManager.deleteAllCloudDataForUser(user.uid)
                        if (!wiped) {
                            showMessage("Could not remove cloud data right now. Try again online.")
                            return@launch
                        }
                        when (val retry = authManager.deleteAuthUser()) {
                            DeleteAccountResult.Success -> {
                                showMessage("Account and cloud data deleted.")
                                onComplete()
                            }
                            is DeleteAccountResult.Error -> showMessage(retry.message)
                            DeleteAccountResult.RequiresRecentLogin -> showMessage("Please sign in again and retry.")
                        }
                    }
                    DeleteAccountResult.Success -> {
                        syncManager.deleteAllCloudDataForUser(user.uid)
                        showMessage("Account and cloud data deleted.")
                        onComplete()
                    }
                    is DeleteAccountResult.Error -> {
                        showMessage(result.message)
                    }
                }
            } finally {
                _pendingDeleteAccountState.value = false
            }
        }
    }

    fun syncNow() {
        val uid = authManager.currentUser.value?.uid ?: return
        viewModelScope.launch {
            val ok = syncManager.syncNow(uid)
            showMessage(if (ok) "All notes synced" else "Sync couldn't finish. Saved locally.")
        }
    }

    suspend fun loadNoteById(id: String): NoteEntity? = saveLock.withLock { repository.getNoteById(id) }

    suspend fun saveNote(note: NoteEntity): Boolean = saveLock.withLock {
        try {
            repository.saveNote(note)
            NoteReminderScheduler.scheduleForNote(app, note)
            syncManager.pushNoteInBackground(note.id)
            true
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            val next = !note.isPinned
            repository.togglePin(listOf(note.id), next)
            syncManager.pushNoteInBackground(note.id)
            showMessage(if (next) "Pinned to top" else "Unpinned")
        }
    }

    fun toggleArchive(note: NoteEntity) {
        viewModelScope.launch {
            val next = !note.isArchived
            repository.setArchived(listOf(note.id), next)
            syncManager.pushNoteInBackground(note.id)
            _notice.value = NotesNotice(
                message = if (next) "Note archived" else "Moved back to Notes",
                undoAction = {
                    viewModelScope.launch {
                        repository.setArchived(listOf(note.id), !next)
                        syncManager.pushNoteInBackground(note.id)
                    }
                }
            )
        }
    }

    fun toggleLock(note: NoteEntity) {
        viewModelScope.launch {
            val next = !note.isLocked
            repository.setLocked(note.id, next)
            syncManager.pushNoteInBackground(note.id)
            showMessage(if (next) "Note locked" else "Note unlocked")
        }
    }

    fun moveToTrash(ids: List<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            val snapshots = saveLock.withLock { repository.moveToTrash(ids) }
            if (snapshots.isEmpty()) return@launch
            ids.forEach {
                NoteReminderScheduler.cancel(app, it)
                syncManager.pushNoteInBackground(it)
            }
            val msg = if (ids.size == 1) "Moved to Trash" else "${ids.size} notes moved to Trash"
            _notice.value = NotesNotice(
                message = msg,
                undoAction = {
                    viewModelScope.launch {
                        repository.restoreSnapshots(snapshots)
                        snapshots.forEach {
                            NoteReminderScheduler.scheduleForNote(app, it)
                            syncManager.pushNoteInBackground(it.id)
                        }
                    }
                }
            )
        }
    }

    fun restoreFromTrash(ids: List<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.restoreFromTrash(ids)
            ids.forEach { id ->
                repository.getNoteById(id)?.let { NoteReminderScheduler.scheduleForNote(app, it) }
                syncManager.pushNoteInBackground(id)
            }
            showMessage(if (ids.size == 1) "Note restored" else "${ids.size} notes restored")
        }
    }

    fun deletePermanently(ids: List<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            ids.forEach { NoteReminderScheduler.cancel(app, it) }
            repository.deletePermanently(ids)
            syncManager.deleteRemoteNotes(ids)
            showMessage(if (ids.size == 1) "Deleted forever" else "${ids.size} notes deleted forever")
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            val ids = repository.getTrashedNotes().map { it.id }
            if (ids.isNotEmpty()) deletePermanently(ids)
        }
    }

    fun duplicateNote(note: NoteEntity) {
        viewModelScope.launch {
            val copy = repository.duplicateNote(note)
            syncManager.pushNoteInBackground(copy.id)
            showMessage("Note duplicated")
        }
    }

    fun toggleChecklistItem(noteId: String, itemId: String, isDone: Boolean) {
        viewModelScope.launch {
            repository.updateChecklistItem(noteId, itemId, isDone, preferences.moveDoneToBottom.value)
            syncManager.pushNoteInBackground(noteId)
        }
    }

    fun snoozeReminder(note: NoteEntity, delayMillis: Long) {
        val nextTime = System.currentTimeMillis() + delayMillis
        viewModelScope.launch {
            repository.updateReminder(note.id, nextTime)
            NoteReminderScheduler.schedule(app, note.id, note.title, note.content, nextTime)
            syncManager.pushNoteInBackground(note.id)
            showMessage("Reminder snoozed")
        }
    }

    fun clearReminder(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateReminder(note.id, null)
            NoteReminderScheduler.cancel(app, note.id)
            syncManager.pushNoteInBackground(note.id)
            showMessage("Reminder cleared")
        }
    }

    fun startSelection(initialId: String? = null) {
        _isSelectionMode.value = true
        _selectedIds.value = if (initialId != null) setOf(initialId) else emptySet()
    }

    fun toggleSelection(id: String) {
        val current = _selectedIds.value
        val updated = if (id in current) current - id else current + id
        _selectedIds.value = updated
        _isSelectionMode.value = updated.isNotEmpty()
    }

    fun selectAllVisible(ids: List<String>) {
        _isSelectionMode.value = true
        _selectedIds.value = ids.toSet()
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
        _isSelectionMode.value = false
    }

    fun applyBatchPin(pinned: Boolean) {
        val ids = _selectedIds.value.toList()
        clearSelection()
        viewModelScope.launch {
            repository.togglePin(ids, pinned)
            ids.forEach { syncManager.pushNoteInBackground(it) }
            showMessage(if (pinned) "Pinned ${ids.size}" else "Unpinned ${ids.size}")
        }
    }

    fun applyBatchArchive(archived: Boolean) {
        val ids = _selectedIds.value.toList()
        clearSelection()
        viewModelScope.launch {
            repository.setArchived(ids, archived)
            ids.forEach { syncManager.pushNoteInBackground(it) }
            showMessage(if (archived) "Archived ${ids.size}" else "Unarchived ${ids.size}")
        }
    }

    fun applyBatchColor(hex: String) {
        val ids = _selectedIds.value.toList()
        clearSelection()
        viewModelScope.launch {
            repository.setColor(ids, hex)
            ids.forEach { syncManager.pushNoteInBackground(it) }
            showMessage("Color updated")
        }
    }

    fun deleteSelectedNotes() {
        val ids = _selectedIds.value.toList()
        val dest = _destination.value
        clearSelection()
        if (dest == NotesDestination.TRASH) deletePermanently(ids) else moveToTrash(ids)
    }

    fun restoreSelectedNotes() {
        val ids = _selectedIds.value.toList()
        clearSelection()
        restoreFromTrash(ids)
    }

    fun shareNote(context: Context, note: NoteEntity) {
        val body = LocalNotesTransfer.formatNoteText(note, asMarkdown = false)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, note.title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(intent, "Share Note").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun showMessage(msg: String) {
        _notice.value = NotesNotice(msg)
    }

    fun clearNotice(notice: NotesNotice) {
        _notice.compareAndSet(notice, null)
    }

    private fun filterAndSort(source: SourceLists, filter: FilterQuery): List<NoteEntity> {
        val base = when (filter.destination) {
            NotesDestination.NOTES -> source.active
            NotesDestination.ARCHIVE -> source.archived
            NotesDestination.TRASH -> source.trashed
            NotesDestination.REMINDERS -> (source.active + source.archived)
                .filter { it.reminderTime != null }
                .sortedBy { it.reminderTime }
        }

        val q = filter.query.trim()
        val filtered = base.filter { note ->
            val matchesFilter = when {
                filter.destination == NotesDestination.TRASH || filter.destination == NotesDestination.REMINDERS -> true
                filter.filter == NotesUiState.FILTER_ALL -> true
                filter.filter == NotesUiState.FILTER_PINNED -> note.isPinned
                filter.filter == NotesUiState.FILTER_CHECKLISTS -> note.checklistJson != "[]" && note.checklistJson.isNotBlank()
                filter.filter == NotesUiState.FILTER_LOCKED -> note.isLocked
                else -> note.category.equals(filter.filter, ignoreCase = true)
            }
            val matchesTag = filter.tag == null || note.getTags().any { it.equals(filter.tag, ignoreCase = true) }
            val matchesQuery = q.isEmpty() ||
                note.title.contains(q, ignoreCase = true) ||
                (!note.isLocked && note.content.contains(q, ignoreCase = true)) ||
                note.category.contains(q, ignoreCase = true) ||
                note.getTags().any { it.contains(q, ignoreCase = true) } ||
                (!note.isLocked && checklistContains(note.checklistJson, q))
            matchesFilter && matchesTag && matchesQuery
        }

        if (filter.destination == NotesDestination.TRASH) return filtered
        if (filter.destination == NotesDestination.REMINDERS) return filtered

        return when (filter.sort) {
            NotesSortOrder.RECENT -> filtered.sortedWith(
                compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt }
            )
            NotesSortOrder.CREATED -> filtered.sortedWith(
                compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.createdAt }
            )
            NotesSortOrder.ALPHABETICAL -> filtered.sortedWith(
                compareByDescending<NoteEntity> { it.isPinned }
                    .thenBy { it.title.ifBlank { it.content }.trim().lowercase() }
            )
            NotesSortOrder.CATEGORY -> filtered.sortedWith(
                compareByDescending<NoteEntity> { it.isPinned }
                    .thenBy { it.category.lowercase() }
                    .thenByDescending { it.updatedAt }
            )
            NotesSortOrder.REMINDER -> filtered.sortedWith(
                compareByDescending<NoteEntity> { it.isPinned }
                    .thenBy { it.reminderTime ?: Long.MAX_VALUE }
                    .thenByDescending { it.updatedAt }
            )
        }
    }

    private fun checklistContains(json: String, query: String): Boolean {
        if (json.isBlank() || json == "[]") return false
        return try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                if (array.getJSONObject(i).optString("text", "").contains(query, ignoreCase = true)) {
                    return true
                }
            }
            false
        } catch (_: Exception) {
            false
        }
    }
}
