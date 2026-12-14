package com.faisal.notes.ui.notes

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.faisal.notes.NotesApplication
import com.faisal.notes.data.local.LocalNotesTransfer
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.notifications.NotificationHelper
import com.faisal.notes.security.BiometricHelper
import com.faisal.notes.ui.auth.WelcomeSignInScreen
import com.faisal.notes.ui.lock.AppLockScreen
import com.faisal.notes.ui.theme.AccentTheme
import com.faisal.notes.ui.theme.NotesTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext

@Composable
fun NotesApp(
    activity: FragmentActivity,
    viewModel: NotesViewModel = viewModel()
) {
    val context = LocalContext.current
    val app = NotesApplication.instance
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isDeletingAccount by viewModel.isDeletingAccount.collectAsStateWithLifecycle()

    val draftPrefs = remember { context.getSharedPreferences("notes_draft", Context.MODE_PRIVATE) }
    val draftAdapter = remember { LocalNotesTransfer.moshi.adapter(NoteDraftSnapshot::class.java) }

    var editor by remember {
        val restored = draftPrefs.getString("active_draft", null)?.let { raw ->
            runCatching { draftAdapter.fromJson(raw)?.let(NoteEditorDraft::restore) }.getOrNull()
        }
        mutableStateOf(restored)
    }

    var isUnlocked by remember { mutableStateOf(!uiState.appLockEnabled) }
    var lockError by remember { mutableStateOf<String?>(null) }
    var showTemplates by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    // Auto-persist open editor draft so process death or rotation never loses work.
    LaunchedEffect(editor) {
        val draft = editor ?: return@LaunchedEffect
        snapshotFlow { draft.snapshot() }.collectLatest { snap ->
            delay(250L)
            if (editor === draft) {
                val json = withContext(Dispatchers.Default) { draftAdapter.toJson(snap) }
                draftPrefs.edit().putString("active_draft", json).apply()
            }
        }
    }

    // Handle deep link from reminder notification.
    val pendingNoteId by app.pendingNoteId.collectAsStateWithLifecycle()
    LaunchedEffect(pendingNoteId) {
        val id = pendingNoteId ?: return@LaunchedEffect
        NotificationHelper.cancelReminderNotification(context, id)
        val note = viewModel.loadNoteById(id)
        if (note != null && !note.isDeleted) {
            if (note.isLocked && BiometricHelper.isDeviceLockOrBiometricAvailable(context)) {
                BiometricHelper.authenticate(
                    activity = activity,
                    title = "Unlock Note",
                    subtitle = "Verify to open this locked note",
                    onSuccess = { editor = NoteEditorDraft(note) },
                    onError = { viewModel.showMessage(it) }
                )
            } else {
                editor = NoteEditorDraft(note)
            }
        }
        app.pendingNoteId.compareAndSet(id, null)
    }

    // Handle text shared from another app into a fresh note.
    val pendingSharedText by app.pendingSharedText.collectAsStateWithLifecycle()
    LaunchedEffect(pendingSharedText) {
        val text = pendingSharedText ?: return@LaunchedEffect
        editor = NoteEditorDraft(
            original = null,
            base = NoteEntity(
                title = text.lineSequence().firstOrNull()?.take(60).orEmpty(),
                content = text,
                category = uiState.defaultCategory,
                colorHex = uiState.defaultColorHex
            )
        )
        app.pendingSharedText.compareAndSet(text, null)
    }

    val openNoteWithAuth: (NoteEntity) -> Unit = { note ->
        if (uiState.destination == NotesDestination.TRASH) {
            viewModel.restoreFromTrash(listOf(note.id))
        } else if (note.isLocked && BiometricHelper.isDeviceLockOrBiometricAvailable(context)) {
            BiometricHelper.authenticate(
                activity = activity,
                title = "Unlock Note",
                subtitle = "Authenticate to view or edit",
                onSuccess = { editor = NoteEditorDraft(note) },
                onError = { viewModel.showMessage(it) }
            )
        } else {
            editor = NoteEditorDraft(note)
        }
    }

    BackHandler(enabled = editor == null && uiState.isSelectionMode) {
        viewModel.clearSelection()
    }

    NotesTheme(
        themeMode = uiState.themeMode,
        accentTheme = AccentTheme.byId(uiState.accentThemeId),
        fontStyle = uiState.fontStyle,
        fontSize = uiState.fontSize
    ) {
        when {
            uiState.appLockEnabled && !isUnlocked -> {
                AppLockScreen(
                    errorMessage = lockError,
                    onUnlockClick = {
                        lockError = null
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "Unlock Notes",
                            subtitle = "Use your fingerprint or screen lock",
                            onSuccess = { isUnlocked = true },
                            onError = { lockError = it }
                        )
                    }
                )
            }
            !uiState.hasCompletedOnboarding && uiState.authUser == null -> {
                WelcomeSignInScreen(
                    isSigningIn = uiState.isSigningIn,
                    errorMessage = uiState.authError,
                    isCloudConfigured = uiState.isCloudConfigured,
                    onGoogleSignIn = { viewModel.signInWithGoogle(activity) },
                    onContinueOffline = { viewModel.continueOffline() }
                )
            }
            editor != null -> {
                val activeDraft = editor!!
                key(activeDraft) {
                    activeDraft.EditorScreen(
                        onDismiss = {
                            if (editor === activeDraft) {
                                editor = null
                                draftPrefs.edit().remove("active_draft").apply()
                            }
                        },
                        onSave = viewModel::saveNote,
                        onDelete = { id -> viewModel.moveToTrash(listOf(id)) },
                        onShare = { note -> viewModel.shareNote(context, note) },
                        onToast = viewModel::showMessage
                    )
                }
            }
            else -> {
                NotesHomeScreen(
                    uiState = uiState,
                    onDestinationChange = viewModel::setDestination,
                    onSearchChange = viewModel::setSearchQuery,
                    onFilterChange = viewModel::setSelectedFilter,
                    onTagSelect = viewModel::setSelectedTag,
                    onToggleViewMode = viewModel::toggleViewMode,
                    onSortChange = viewModel::setSortOrder,
                    onCreateNote = {
                        editor = NoteEditorDraft.fromDefaults(uiState.defaultCategory, uiState.defaultColorHex)
                    },
                    onOpenTemplates = { showTemplates = true },
                    onOpenNote = openNoteWithAuth,
                    onTogglePin = viewModel::togglePin,
                    onToggleArchive = viewModel::toggleArchive,
                    onToggleLock = { note ->
                        if (note.isLocked && BiometricHelper.isDeviceLockOrBiometricAvailable(context)) {
                            BiometricHelper.authenticate(
                                activity = activity,
                                title = "Remove Lock",
                                subtitle = "Authenticate to unlock this note",
                                onSuccess = { viewModel.toggleLock(note) },
                                onError = { viewModel.showMessage(it) }
                            )
                        } else {
                            viewModel.toggleLock(note)
                        }
                    },
                    onToggleChecklistItem = viewModel::toggleChecklistItem,
                    onDuplicate = viewModel::duplicateNote,
                    onShare = { note -> viewModel.shareNote(context, note) },
                    onDeleteNote = { note ->
                        if (uiState.destination == NotesDestination.TRASH) {
                            viewModel.deletePermanently(listOf(note.id))
                        } else {
                            viewModel.moveToTrash(listOf(note.id))
                        }
                    },
                    onRestoreNote = { note -> viewModel.restoreFromTrash(listOf(note.id)) },
                    onEmptyTrash = viewModel::emptyTrash,
                    onStartSelection = viewModel::startSelection,
                    onToggleSelect = viewModel::toggleSelection,
                    onSelectAll = { viewModel.selectAllVisible(uiState.notes.map { it.id }) },
                    onClearSelection = viewModel::clearSelection,
                    onBatchPin = {
                        val allPinned = uiState.notes.filter { it.id in uiState.selectedIds }.all { it.isPinned }
                        viewModel.applyBatchPin(!allPinned)
                    },
                    onBatchArchive = {
                        viewModel.applyBatchArchive(uiState.destination != NotesDestination.ARCHIVE)
                    },
                    onBatchColor = viewModel::applyBatchColor,
                    onBatchDelete = viewModel::deleteSelectedNotes,
                    onBatchRestore = viewModel::restoreSelectedNotes,
                    onOpenSettings = { showSettings = true },
                    onSyncNow = viewModel::syncNow,
                    onClearNotice = viewModel::clearNotice
                )
            }
        }

        if (showTemplates) {
            NotesTemplatesSheet(
                onSelect = { template ->
                    showTemplates = false
                    editor = template.buildDraft(uiState.defaultCategory, uiState.defaultColorHex)
                },
                onDismiss = { showTemplates = false }
            )
        }

        if (showSettings) {
            SettingsSheet(
                uiState = uiState,
                isDeletingAccount = isDeletingAccount,
                onGoogleSignIn = { viewModel.signInWithGoogle(activity) },
                onSignOut = viewModel::signOut,
                onDeleteAccount = {
                    viewModel.deleteAccountAndCloudData(activity) {
                        showSettings = false
                    }
                },
                onSyncNow = viewModel::syncNow,
                onAutoSyncChange = viewModel::setAutoSyncEnabled,
                onThemeModeChange = viewModel::setThemeMode,
                onAccentChange = viewModel::setAccentTheme,
                onFontStyleChange = viewModel::setFontStyle,
                onFontSizeChange = viewModel::setFontSize,
                onCompactChange = viewModel::setCompactCards,
                onMoveDoneChange = viewModel::setMoveDoneToBottom,
                onRemindersChange = viewModel::setRemindersEnabled,
                onAppLockChange = { enabled ->
                    viewModel.setAppLockEnabled(enabled)
                    isUnlocked = true
                },
                onHapticsChange = viewModel::setHapticsEnabled,
                onToast = viewModel::showMessage,
                onDismiss = { showSettings = false }
            )
        }
    }
}
