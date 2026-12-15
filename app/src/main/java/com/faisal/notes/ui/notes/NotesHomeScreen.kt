package com.faisal.notes.ui.notes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.data.local.NotesSortOrder
import com.faisal.notes.data.sync.SyncState
import com.faisal.notes.ui.components.BrandLogoIcon
import com.faisal.notes.ui.components.GradientActionButton
import com.faisal.notes.ui.components.SwipeActionRow
import com.faisal.notes.ui.components.rememberSoftLandingFlingBehavior
import com.faisal.notes.ui.components.softShadow
import com.faisal.notes.ui.theme.DayBluePrimary
import com.faisal.notes.ui.theme.LocalAccentTheme
import com.faisal.notes.ui.theme.LocalAmoledBlack
import com.faisal.notes.ui.theme.NoteCardPalette
import com.faisal.notes.ui.theme.SuccessEmerald
import com.faisal.notes.ui.theme.accentGradient
import com.faisal.notes.ui.theme.isAppInDark
import com.faisal.notes.ui.theme.primaryText

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NotesHomeScreen(
    uiState: NotesUiState,
    onDestinationChange: (NotesDestination) -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onTagSelect: (String?) -> Unit,
    onToggleViewMode: () -> Unit,
    onSortChange: (NotesSortOrder) -> Unit,
    onCreateNote: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenNote: (NoteEntity) -> Unit,
    onTogglePin: (NoteEntity) -> Unit,
    onToggleArchive: (NoteEntity) -> Unit,
    onToggleLock: (NoteEntity) -> Unit,
    onToggleChecklistItem: (noteId: String, itemId: String, isDone: Boolean) -> Unit,
    onDuplicate: (NoteEntity) -> Unit,
    onShare: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onRestoreNote: (NoteEntity) -> Unit,
    onEmptyTrash: () -> Unit,
    onStartSelection: (String?) -> Unit,
    onToggleSelect: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onBatchPin: () -> Unit,
    onBatchArchive: () -> Unit,
    onBatchColor: (String) -> Unit,
    onBatchDelete: () -> Unit,
    onBatchRestore: () -> Unit,
    onOpenSettings: () -> Unit,
    onSyncNow: () -> Unit,
    onClearNotice: (NotesNotice) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showSortMenu by remember { mutableStateOf(false) }
    var showTagsSheet by remember { mutableStateOf(false) }
    var showBatchDeleteConfirm by remember { mutableStateOf(false) }
    var showEmptyTrashConfirm by remember { mutableStateOf(false) }
    var showBatchColorSheet by remember { mutableStateOf(false) }

    val filters = remember {
        listOf(
            NotesUiState.FILTER_ALL,
            NotesUiState.FILTER_PINNED,
            NotesUiState.FILTER_CHECKLISTS,
            NotesUiState.FILTER_LOCKED,
            "Personal",
            "Work",
            "Lists",
            "Ideas",
            "Journal",
            "Urgent"
        )
    }

    LaunchedEffect(uiState.notice) {
        val notice = uiState.notice ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = notice.message,
            actionLabel = if (notice.undoAction != null) notice.undoLabel else null,
            duration = if (notice.undoAction != null) SnackbarDuration.Long else SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            notice.undoAction?.invoke()
        }
        onClearNotice(notice)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 84.dp)
            )
        },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                AnimatedContent(targetState = uiState.isSelectionMode, label = "header_mode") { selecting ->
                    if (selecting) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onClearSelection) {
                                    Icon(Icons.Rounded.Close, "Cancel selection")
                                }
                                Text(
                                    text = "${uiState.selectedIds.size} selected",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val allSelected = uiState.notes.isNotEmpty() && uiState.selectedIds.size == uiState.notes.size
                                TextButton(onClick = { if (allSelected) onClearSelection() else onSelectAll() }) {
                                    Text(if (allSelected) "None" else "All")
                                }
                                if (uiState.destination == NotesDestination.TRASH) {
                                    IconButton(onClick = onBatchRestore, enabled = uiState.selectedIds.isNotEmpty()) {
                                        Icon(Icons.Outlined.RestoreFromTrash, "Restore selected")
                                    }
                                } else {
                                    IconButton(onClick = onBatchPin, enabled = uiState.selectedIds.isNotEmpty()) {
                                        Icon(Icons.Outlined.PushPin, "Pin selected")
                                    }
                                    IconButton(onClick = { showBatchColorSheet = true }, enabled = uiState.selectedIds.isNotEmpty()) {
                                        Icon(Icons.Outlined.Palette, "Color selected")
                                    }
                                    IconButton(onClick = onBatchArchive, enabled = uiState.selectedIds.isNotEmpty()) {
                                        Icon(
                                            if (uiState.destination == NotesDestination.ARCHIVE) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                            "Archive selected"
                                        )
                                    }
                                }
                                IconButton(onClick = { showBatchDeleteConfirm = true }, enabled = uiState.selectedIds.isNotEmpty()) {
                                    Icon(
                                        Icons.Outlined.Delete,
                                        "Delete selected",
                                        tint = if (uiState.selectedIds.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (uiState.destination == NotesDestination.NOTES) {
                                    BrandLogoIcon(
                                        modifier = Modifier.size(34.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(accentGradient(), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (uiState.destination) {
                                                NotesDestination.NOTES -> Icons.Rounded.Description
                                                NotesDestination.REMINDERS -> Icons.Rounded.NotificationsActive
                                                NotesDestination.ARCHIVE -> Icons.Rounded.Archive
                                                NotesDestination.TRASH -> Icons.Rounded.Delete
                                            },
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = uiState.destination.label,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    val subtitle = when (uiState.destination) {
                                        NotesDestination.NOTES -> "${uiState.totalActiveCount} notes"
                                        NotesDestination.REMINDERS -> "${uiState.upcomingRemindersCount} upcoming"
                                        NotesDestination.ARCHIVE -> "${uiState.archiveCount} archived"
                                        NotesDestination.TRASH -> "Auto-deletes after 30 days"
                                    }
                                    Text(
                                        text = subtitle,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (uiState.authUser != null) {
                                    IconButton(onClick = onSyncNow, modifier = Modifier.size(36.dp)) {
                                        when (uiState.syncState) {
                                            SyncState.Syncing -> CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp
                                            )
                                            is SyncState.Synced -> Icon(
                                                Icons.Rounded.CloudDone,
                                                "Synced",
                                                tint = SuccessEmerald,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            is SyncState.Error -> Icon(
                                                Icons.Outlined.CloudOff,
                                                "Sync offline",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            SyncState.Idle -> Icon(
                                                Icons.Rounded.CloudSync,
                                                "Sync now",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }
                                if (uiState.destination == NotesDestination.TRASH && uiState.notes.isNotEmpty()) {
                                    TextButton(onClick = { showEmptyTrashConfirm = true }) {
                                        Text("Empty", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                                    }
                                } else {
                                    IconButton(onClick = onToggleViewMode, modifier = Modifier.size(36.dp)) {
                                        Icon(
                                            if (uiState.isGridView) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                                            "Switch layout",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Box {
                                        IconButton(onClick = { showSortMenu = true }, modifier = Modifier.size(36.dp)) {
                                            Icon(
                                                Icons.AutoMirrored.Outlined.Sort,
                                                "Sort notes",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                                            NotesSortOrder.entries.forEach { order ->
                                                DropdownMenuItem(
                                                    text = { Text(order.label) },
                                                    trailingIcon = {
                                                        if (uiState.sortOrder == order) {
                                                            Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                                                        }
                                                    },
                                                    onClick = { showSortMenu = false; onSortChange(order) }
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                // Google Account avatar or Settings button
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .clickable { onOpenSettings() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val user = uiState.authUser
                                    if (user != null && !user.photoUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = user.photoUrl,
                                            contentDescription = "Account & Settings",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else if (user != null) {
                                        Text(
                                            text = user.initials,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primaryText
                                        )
                                    } else {
                                        Icon(
                                            Icons.Outlined.Settings,
                                            "Settings",
                                            tint = MaterialTheme.colorScheme.primaryText,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "Search notes, checklists, #tags…",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Search,
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, "Clear search")
                                }
                            }
                            if (uiState.allTags.isNotEmpty()) {
                                IconButton(onClick = { showTagsSheet = true }) {
                                    Icon(
                                        Icons.Rounded.Tag,
                                        "Filter by tag",
                                        tint = if (uiState.selectedTag != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                )

                if (uiState.destination == NotesDestination.NOTES || uiState.destination == NotesDestination.ARCHIVE) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filters, key = { it }) { filter ->
                            val selected = uiState.selectedFilter == filter
                            val isDark = isAppInDark()
                            Box(
                                modifier = Modifier
                                    .then(
                                        if (selected) {
                                            Modifier.softShadow(
                                                8.dp,
                                                RoundedCornerShape(14.dp),
                                                color = DayBluePrimary.copy(alpha = 0.25f)
                                            )
                                        } else Modifier
                                    )
                                    .clip(RoundedCornerShape(14.dp))
                                    .then(
                                        if (selected) Modifier.background(accentGradient())
                                        else Modifier
                                            .background(if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White)
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline,
                                                RoundedCornerShape(14.dp)
                                            )
                                    )
                                    .clickable { onFilterChange(filter) }
                                    .padding(horizontal = 16.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filter,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = uiState.selectedTag != null) {
                    uiState.selectedTag?.let { activeTag ->
                        Row(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onTagSelect(null) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("#$activeTag", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primaryText)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Rounded.Close, "Clear tag", tint = MaterialTheme.colorScheme.primaryText, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> Unit
                uiState.notes.isEmpty() -> EmptyNotesState(
                    destination = uiState.destination,
                    searchQuery = uiState.searchQuery,
                    onCreateNote = onCreateNote
                )
                uiState.isGridView -> {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        flingBehavior = rememberSoftLandingFlingBehavior(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 128.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalItemSpacing = 10.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.notes, key = { it.id }, contentType = { "note" }) { note ->
                            NoteCard(
                                note = note,
                                searchQuery = uiState.searchQuery,
                                compact = uiState.compactCards,
                                isTrashView = uiState.destination == NotesDestination.TRASH,
                                isSelectionMode = uiState.isSelectionMode,
                                isSelected = note.id in uiState.selectedIds,
                                onClick = { onOpenNote(note) },
                                onLongClick = { if (!uiState.isSelectionMode) onStartSelection(note.id) },
                                onToggleSelect = { onToggleSelect(note.id) },
                                onTogglePin = { onTogglePin(note) },
                                onToggleArchive = { onToggleArchive(note) },
                                onToggleLock = { onToggleLock(note) },
                                onToggleChecklistItem = { itemId, isDone -> onToggleChecklistItem(note.id, itemId, isDone) },
                                onDuplicate = { onDuplicate(note) },
                                onShare = { onShare(note) },
                                onDelete = { onDeleteNote(note) },
                                onRestore = { onRestoreNote(note) },
                                modifier = Modifier.animateItem()
                            )
                        }
                        item(key = "grid_end", span = StaggeredGridItemSpan.FullLine) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        flingBehavior = rememberSoftLandingFlingBehavior(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.notes, key = { it.id }, contentType = { "note" }) { note ->
                            val isTrash = uiState.destination == NotesDestination.TRASH
                            SwipeActionRow(
                                enabled = !uiState.isSelectionMode,
                                rightIcon = if (isTrash) Icons.Outlined.RestoreFromTrash else Icons.Rounded.PushPin,
                                rightTint = MaterialTheme.colorScheme.primary,
                                leftIcon = if (isTrash) Icons.Outlined.Delete else if (note.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                leftTint = if (isTrash) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                rightLabel = if (isTrash) "Restore" else if (note.isPinned) "Unpin" else "Pin",
                                leftLabel = if (isTrash) "Delete forever" else if (note.isArchived) "Unarchive" else "Archive",
                                onSwipeRight = { if (isTrash) onRestoreNote(note) else onTogglePin(note) },
                                onSwipeLeft = { if (isTrash) onDeleteNote(note) else onToggleArchive(note) },
                                modifier = Modifier.animateItem()
                            ) {
                                NoteCard(
                                    note = note,
                                    searchQuery = uiState.searchQuery,
                                    compact = uiState.compactCards,
                                    isTrashView = isTrash,
                                    isSelectionMode = uiState.isSelectionMode,
                                    isSelected = note.id in uiState.selectedIds,
                                    onClick = { onOpenNote(note) },
                                    onLongClick = { if (!uiState.isSelectionMode) onStartSelection(note.id) },
                                    onToggleSelect = { onToggleSelect(note.id) },
                                    onTogglePin = { onTogglePin(note) },
                                    onToggleArchive = { onToggleArchive(note) },
                                    onToggleLock = { onToggleLock(note) },
                                    onToggleChecklistItem = { itemId, isDone -> onToggleChecklistItem(note.id, itemId, isDone) },
                                    onDuplicate = { onDuplicate(note) },
                                    onShare = { onShare(note) },
                                    onDelete = { onDeleteNote(note) },
                                    onRestore = { onRestoreNote(note) }
                                )
                            }
                        }
                    }
                }
            }

            // Floating bottom navigation capsule
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.softShadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(28.dp),
                        color = Color.Black.copy(alpha = if (isAppInDark()) 0.45f else 0.12f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavPill(
                            icon = Icons.Rounded.Description,
                            label = "Notes",
                            selected = uiState.destination == NotesDestination.NOTES,
                            onClick = { onDestinationChange(NotesDestination.NOTES) }
                        )
                        BottomNavPill(
                            icon = Icons.Outlined.Notifications,
                            label = "Alerts",
                            selected = uiState.destination == NotesDestination.REMINDERS,
                            badge = uiState.upcomingRemindersCount,
                            onClick = { onDestinationChange(NotesDestination.REMINDERS) }
                        )
                        BottomNavPill(
                            icon = Icons.Outlined.Archive,
                            label = "Archive",
                            selected = uiState.destination == NotesDestination.ARCHIVE,
                            onClick = { onDestinationChange(NotesDestination.ARCHIVE) }
                        )
                        BottomNavPill(
                            icon = Icons.Outlined.Delete,
                            label = "Trash",
                            selected = uiState.destination == NotesDestination.TRASH,
                            badge = uiState.trashCount,
                            onClick = { onDestinationChange(NotesDestination.TRASH) }
                        )
                    }
                }
            }

            // Create FABs (New Note + Templates)
            AnimatedVisibility(
                visible = !uiState.isSelectionMode && uiState.destination != NotesDestination.TRASH,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 18.dp, bottom = 84.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .size(44.dp)
                            .softShadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .clickable { onOpenTemplates() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                "Templates",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .softShadow(
                                12.dp,
                                CircleShape,
                                color = DayBluePrimary.copy(alpha = 0.35f)
                            )
                            .background(accentGradient(), CircleShape)
                            .clip(CircleShape)
                            .clickable { onCreateNote() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            "New note",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }

    if (showTagsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTagsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text("Filter by tag", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.allTags.forEach { tag ->
                        val selected = uiState.selectedTag.equals(tag, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onTagSelect(tag)
                                showTagsSheet = false
                            },
                            label = { Text("#$tag") }
                        )
                    }
                }
            }
        }
    }

    if (showBatchColorSheet) {
        val isDark = isAppInDark()
        val isAmoled = LocalAmoledBlack.current
        val accent = LocalAccentTheme.current
        ModalBottomSheet(
            onDismissRequest = { showBatchColorSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text("Change note color", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NoteCardPalette.options.forEach { (hex, label) ->
                        val swatch = NoteCardPalette.resolve(hex, isDark, isAmoled, accent)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = swatch.containerColor,
                            border = BorderStroke(1.5.dp, swatch.accentPrimary),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onBatchColor(hex)
                                    showBatchColorSheet = false
                                }
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = swatch.titleColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBatchDeleteConfirm) {
        val isTrash = uiState.destination == NotesDestination.TRASH
        val count = uiState.selectedIds.size
        AlertDialog(
            onDismissRequest = { showBatchDeleteConfirm = false },
            title = { Text(if (isTrash) "Delete $count forever?" else "Move $count to Trash?") },
            text = {
                Text(
                    if (isTrash) "These notes will be permanently deleted from this device and your synced account."
                    else "You can restore them from Trash within 30 days."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { showBatchDeleteConfirm = false; onBatchDelete() }
                ) { Text(if (isTrash) "Delete forever" else "Move to Trash") }
            },
            dismissButton = {
                TextButton(onClick = { showBatchDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showEmptyTrashConfirm) {
        AlertDialog(
            onDismissRequest = { showEmptyTrashConfirm = false },
            title = { Text("Empty Trash?") },
            text = { Text("All ${uiState.trashCount} notes in Trash will be permanently deleted.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { showEmptyTrashConfirm = false; onEmptyTrash() }
                ) { Text("Empty Trash") }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun BottomNavPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badge: Int = 0,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (selected) 14.dp else 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) MaterialTheme.colorScheme.primaryText else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                if (badge > 0 && !selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(7.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
            }
            if (selected) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primaryText
                )
            }
        }
    }
}

@Composable
private fun EmptyNotesState(
    destination: NotesDestination,
    searchQuery: String,
    onCreateNote: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (destination) {
                    NotesDestination.NOTES -> Icons.Rounded.Description
                    NotesDestination.REMINDERS -> Icons.Rounded.NotificationsActive
                    NotesDestination.ARCHIVE -> Icons.Outlined.Archive
                    NotesDestination.TRASH -> Icons.Outlined.Delete
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryText,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = when {
                searchQuery.isNotBlank() -> "No matches for \"$searchQuery\""
                destination == NotesDestination.NOTES -> "Your canvas is ready"
                destination == NotesDestination.REMINDERS -> "No scheduled reminders"
                destination == NotesDestination.ARCHIVE -> "Archive is empty"
                else -> "Trash is spotless"
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = when {
                searchQuery.isNotBlank() -> "Try a different keyword, category, or tag."
                destination == NotesDestination.NOTES -> "Tap + to capture a thought, checklist, or template."
                destination == NotesDestination.REMINDERS -> "Set a reminder inside any note to get snoozable alerts."
                destination == NotesDestination.ARCHIVE -> "Swipe left on any note in list view to archive it."
                else -> "Deleted notes stay here for 30 days before permanent removal."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (destination == NotesDestination.NOTES && searchQuery.isBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            GradientActionButton(
                onClick = onCreateNote,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(44.dp)
                    .softShadow(8.dp, RoundedCornerShape(14.dp), color = DayBluePrimary.copy(alpha = 0.25f))
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp), tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Note", fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    }
}
