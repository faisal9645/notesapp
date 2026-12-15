package com.faisal.notes.ui.notes

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.faisal.notes.data.local.LocalNotesTransfer
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.ui.theme.LocalAccentTheme
import com.faisal.notes.ui.theme.LocalAmoledBlack
import com.faisal.notes.ui.theme.LocalBodyFontSize
import com.faisal.notes.ui.theme.NoteCardPalette
import com.faisal.notes.ui.theme.accentGradient
import com.faisal.notes.ui.theme.isAppInDark
import com.faisal.notes.util.DateTimeFormatter
import com.faisal.notes.util.MarkdownHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditorDraft.EditorScreen(
    onDismiss: () -> Unit,
    onSave: suspend (NoteEntity) -> Boolean,
    onDelete: ((String) -> Unit)?,
    onShare: (NoteEntity) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = isAppInDark()
    val isAmoled = LocalAmoledBlack.current
    val accent = LocalAccentTheme.current
    val bodySizeSp = LocalBodyFontSize.current.bodySp
    val colors = remember(colorHex, isDark, isAmoled, accent) {
        NoteCardPalette.resolve(colorHex, isDark, isAmoled, accent)
    }

    var isChecklistVisible by remember { mutableStateOf(checklistItems.isNotEmpty()) }
    var isPreviewMode by remember { mutableStateOf(false) }
    var showStylePanel by remember { mutableStateOf(false) }
    var showTagsRow by remember { mutableStateOf(tags.isNotEmpty()) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }

    var contentField by remember(content) {
        mutableStateOf(TextFieldValue(content, TextRange(content.length)))
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) onToast("Enable notifications so reminders can alert you")
    }

    val exportMdLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        val note = noteToSave() ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            scope.launch {
                runCatching { LocalNotesTransfer.exportNoteAsText(context, uri, note, asMarkdown = true) }
                    .onSuccess { onToast("Exported Markdown file") }
                    .onFailure { onToast("Could not export file") }
            }
        }
    }

    val requestNotificationPermission = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val saveAndExit: () -> Unit = {
        if (!saving) {
            val note = noteToSave()
            if (note == null) {
                onDismiss()
            } else {
                val before = snapshot()
                saving = true
                scope.launch {
                    try {
                        if (onSave(note)) {
                            if (before == snapshot()) onDismiss()
                        } else {
                            saveFailed = true
                        }
                    } finally {
                        saving = false
                    }
                }
            }
        }
    }

    if (saveFailed) {
        AlertDialog(
            onDismissRequest = { saveFailed = false },
            title = { Text("Save failed") },
            text = { Text("Couldn't save your note. Your draft is still safe here.") },
            confirmButton = {
                TextButton(onClick = { saveFailed = false; saveAndExit() }) { Text("Retry") }
            },
            dismissButton = {
                TextButton(onClick = { saveFailed = false }) { Text("Keep editing") }
            }
        )
    }

    BackHandler(onBack = saveAndExit)

    val categories = remember { listOf("Personal", "Work", "Lists", "Ideas", "Journal", "Urgent") }
    val wordCount = remember(content) {
        if (content.isBlank()) 0 else content.trim().split("\\s+".toRegex()).size
    }

    fun applyWrap(marker: String) {
        val (updated, sel) = MarkdownHelper.wrapSelection(
            text = contentField.text,
            start = contentField.selection.start,
            end = contentField.selection.end,
            marker = marker
        )
        recordContentChange(newContent = updated)
        contentField = TextFieldValue(updated, TextRange(sel.first, sel.last))
    }

    fun applyLinePrefix(prefix: String) {
        val (updated, cursor) = MarkdownHelper.insertLinePrefix(
            text = contentField.text,
            cursor = contentField.selection.start,
            prefix = prefix
        )
        recordContentChange(newContent = updated)
        contentField = TextFieldValue(updated, TextRange(cursor))
    }

    Scaffold(
        containerColor = colors.containerColor,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.containerColor)
                    .statusBarsPadding()
            ) {
                val isDefaultNoteColor = colorHex.equals("#FFFFFF", ignoreCase = true) ||
                    colorHex.equals("#F8FAFC", ignoreCase = true)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .then(
                            if (isDefaultNoteColor) Modifier.background(accentGradient())
                            else Modifier.background(colors.accentPrimary)
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = saveAndExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Save & back", tint = colors.titleColor)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        enabled = canUndo && !isPreviewMode,
                        onClick = {
                            undo()
                            contentField = TextFieldValue(content, TextRange(content.length))
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Undo,
                            "Undo",
                            tint = if (canUndo && !isPreviewMode) colors.titleColor else colors.secondaryTextColor.copy(alpha = 0.35f)
                        )
                    }
                    IconButton(
                        enabled = canRedo && !isPreviewMode,
                        onClick = {
                            redo()
                            contentField = TextFieldValue(content, TextRange(content.length))
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Redo,
                            "Redo",
                            tint = if (canRedo && !isPreviewMode) colors.titleColor else colors.secondaryTextColor.copy(alpha = 0.35f)
                        )
                    }
                    IconButton(onClick = { isPreviewMode = !isPreviewMode }) {
                        Icon(
                            if (isPreviewMode) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            "Preview Markdown",
                            tint = if (isPreviewMode) colors.accentPrimary else colors.secondaryTextColor
                        )
                    }
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            "Pin",
                            tint = if (isPinned) colors.accentPrimary else colors.secondaryTextColor
                        )
                    }
                    IconButton(onClick = { showReminderDialog = true }) {
                        Icon(
                            if (reminderTime != null) Icons.Rounded.NotificationsActive else Icons.Outlined.Notifications,
                            "Reminder",
                            tint = if (reminderTime != null) colors.accentPrimary else colors.secondaryTextColor
                        )
                    }
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(Icons.Rounded.MoreVert, "More", tint = colors.titleColor)
                        }
                        DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(if (isLocked) "Unlock note" else "Lock note") },
                                leadingIcon = { Icon(if (isLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock, null) },
                                onClick = { showMoreMenu = false; isLocked = !isLocked }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isArchived) "Unarchive" else "Archive") },
                                leadingIcon = { Icon(if (isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive, null) },
                                onClick = { showMoreMenu = false; isArchived = !isArchived; onToast(if (isArchived) "Will archive on save" else "Moved back to Notes") }
                            )
                            DropdownMenuItem(
                                text = { Text("Copy text") },
                                leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                                onClick = {
                                    showMoreMenu = false
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val text = noteToSave()?.let { LocalNotesTransfer.formatNoteText(it, false) } ?: content
                                    cm.setPrimaryClip(ClipData.newPlainText(title.ifBlank { "Note" }, text))
                                    onToast("Copied to clipboard")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Share") },
                                leadingIcon = { Icon(Icons.Outlined.Share, null) },
                                onClick = {
                                    showMoreMenu = false
                                    noteToSave()?.let(onShare)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Export as Markdown") },
                                leadingIcon = { Icon(Icons.Outlined.Download, null) },
                                onClick = {
                                    showMoreMenu = false
                                    val name = (title.ifBlank { "note" }).replace(Regex("[^a-zA-Z0-9_-]+"), "_").take(36)
                                    exportMdLauncher.launch("$name.md")
                                }
                            )
                            if (original != null && onDelete != null) {
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Move to Trash", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        showMoreMenu = false
                                        onDelete(original.id)
                                        onDismiss()
                                    }
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = colors.borderColor.copy(alpha = 0.7f), thickness = 0.8.dp)
            }
        },
        bottomBar = {
            Surface(
                color = colors.containerColor,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    AnimatedVisibility(visible = showStylePanel) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.accentContainer.copy(alpha = 0.45f))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories, key = { it }) { cat ->
                                    val selected = category.equals(cat, ignoreCase = true)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) colors.accentPrimary else colors.containerColor,
                                        border = if (selected) null else BorderStroke(1.dp, colors.borderColor),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { category = cat }
                                    ) {
                                        Text(
                                            text = cat,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else colors.titleColor,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(NoteCardPalette.options, key = { it.first }) { (hex, label) ->
                                    val selected = colorHex.equals(hex, ignoreCase = true)
                                    val swatch = NoteCardPalette.resolve(hex, isDark, isAmoled, accent)
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(swatch.containerColor)
                                            .border(
                                                width = if (selected) 2.4.dp else 1.dp,
                                                color = if (selected) swatch.accentPrimary else swatch.borderColor,
                                                shape = CircleShape
                                            )
                                            .selectable(selected = selected, role = Role.RadioButton) { colorHex = hex }
                                            .semantics { contentDescription = label },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(swatch.accentPrimary, CircleShape)
                                        )
                                        if (selected) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                null,
                                                tint = if (swatch.containerColor.luminance() > 0.5f) swatch.accentPrimary else Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.borderColor.copy(alpha = 0.6f), thickness = 0.8.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ToolbarIcon(Icons.Rounded.Palette, "Color & Category", showStylePanel, colors.accentPrimary, colors.secondaryTextColor) {
                                showStylePanel = !showStylePanel
                            }
                            ToolbarIcon(
                                if (isChecklistVisible) Icons.Rounded.Checklist else Icons.Outlined.Checklist,
                                "Checklist",
                                isChecklistVisible,
                                colors.accentPrimary,
                                colors.secondaryTextColor
                            ) { isChecklistVisible = !isChecklistVisible }
                            ToolbarIcon(Icons.Rounded.Tag, "Tags", showTagsRow, colors.accentPrimary, colors.secondaryTextColor) {
                                showTagsRow = !showTagsRow
                            }
                            if (!isPreviewMode) {
                                ToolbarIcon(Icons.Outlined.FormatBold, "Bold", false, colors.accentPrimary, colors.secondaryTextColor) { applyWrap("**") }
                                ToolbarIcon(Icons.Outlined.FormatItalic, "Italic", false, colors.accentPrimary, colors.secondaryTextColor) { applyWrap("*") }
                                ToolbarIcon(Icons.Outlined.Title, "Heading", false, colors.accentPrimary, colors.secondaryTextColor) { applyLinePrefix("## ") }
                                ToolbarIcon(Icons.AutoMirrored.Outlined.FormatListBulleted, "Bullet", false, colors.accentPrimary, colors.secondaryTextColor) { applyLinePrefix("• ") }
                                ToolbarIcon(Icons.Outlined.FormatQuote, "Quote", false, colors.accentPrimary, colors.secondaryTextColor) { applyLinePrefix("> ") }
                                ToolbarIcon(Icons.Outlined.Schedule, "Timestamp", false, colors.accentPrimary, colors.secondaryTextColor) {
                                    val stamp = DateTimeFormatter.formatCompactDate(System.currentTimeMillis())
                                    val insertPos = contentField.selection.end.coerceIn(0, contentField.text.length)
                                    val updated = contentField.text.substring(0, insertPos) + stamp + contentField.text.substring(insertPos)
                                    recordContentChange(newContent = updated)
                                    contentField = TextFieldValue(updated, TextRange(insertPos + stamp.length))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${wordCount}w",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.secondaryTextColor,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.accentPrimary)
                                .clickable { saveAndExit() }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Save",
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            if (reminderTime != null) {
                val isPast = reminderTime!! <= System.currentTimeMillis()
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isPast) colors.borderColor.copy(alpha = 0.45f) else colors.accentContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showReminderDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isPast) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                            null,
                            tint = if (isPast) colors.secondaryTextColor else colors.accentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = DateTimeFormatter.formatReminder(reminderTime!!) + if (isPast) " • Past due" else "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPast) colors.secondaryTextColor else colors.accentPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Rounded.Close,
                            "Clear reminder",
                            tint = colors.secondaryTextColor,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { reminderTime = null; onToast("Reminder removed") }
                        )
                    }
                }
            }

            // Title input
            BasicTextField(
                value = title,
                onValueChange = { recordContentChange(newTitle = it) },
                textStyle = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.titleColor
                ),
                cursorBrush = SolidColor(colors.accentPrimary),
                singleLine = false,
                maxLines = 3,
                readOnly = isPreviewMode,
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (title.isEmpty()) {
                        Text(
                            text = "Title",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.secondaryTextColor.copy(alpha = 0.45f)
                        )
                    }
                    inner()
                }
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$category • ${if (original != null) "Edited ${DateTimeFormatter.formatCompactDate(original.updatedAt)}" else "New note"}",
                fontSize = 11.5.sp,
                color = colors.secondaryTextColor
            )

            AnimatedVisibility(visible = showTagsRow) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.accentContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("#$tag", fontSize = 12.sp, color = colors.badgeText, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.Rounded.Close,
                                        "Remove tag",
                                        tint = colors.badgeText,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { removeTag(tag) }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newTagInput,
                            onValueChange = { newTagInput = it },
                            placeholder = { Text("Add tag (e.g. travel)", fontSize = 13.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { commitTagInput() }),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accentPrimary,
                                unfocusedBorderColor = colors.borderColor,
                                focusedTextColor = colors.titleColor,
                                unfocusedTextColor = colors.titleColor
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = ::commitTagInput,
                            modifier = Modifier
                                .size(46.dp)
                                .background(colors.accentContainer, RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Rounded.Add, "Add tag", tint = colors.accentPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = colors.borderColor.copy(alpha = 0.55f), thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(14.dp))

            if (isChecklistVisible) {
                if (checklistItems.any { it.isDone }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${checklistItems.count { it.isDone }}/${checklistItems.size} completed",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.secondaryTextColor
                        )
                        TextButton(onClick = ::clearCompletedChecklistItems) {
                            Text("Remove checked", fontSize = 12.sp, color = colors.accentPrimary)
                        }
                    }
                }
                checklistItems.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isDone,
                            onCheckedChange = { checked ->
                                checklistItems = checklistItems.toMutableList().also {
                                    it[index] = item.copy(isDone = checked)
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.accentPrimary,
                                uncheckedColor = colors.borderColor
                            )
                        )
                        BasicTextField(
                            value = item.text,
                            onValueChange = { updated ->
                                checklistItems = checklistItems.toMutableList().also {
                                    it[index] = item.copy(text = updated)
                                }
                            },
                            textStyle = TextStyle(
                                fontSize = bodySizeSp.sp,
                                color = if (item.isDone) colors.secondaryTextColor else colors.titleColor,
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            cursorBrush = SolidColor(colors.accentPrimary),
                            modifier = Modifier.weight(1f)
                        )
                        if (index > 0) {
                            IconButton(
                                onClick = { moveChecklistItem(index, index - 1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, "Move up", tint = colors.secondaryTextColor, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (index < checklistItems.lastIndex) {
                            IconButton(
                                onClick = { moveChecklistItem(index, index + 1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, "Move down", tint = colors.secondaryTextColor, modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(
                            onClick = { checklistItems = checklistItems.toMutableList().also { it.removeAt(index) } },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Rounded.Close, "Remove item", tint = colors.secondaryTextColor, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newChecklistInput,
                        onValueChange = { newChecklistInput = it },
                        placeholder = { Text("Add checklist item...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { commitChecklistInput() }),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentPrimary,
                            unfocusedBorderColor = colors.borderColor,
                            focusedTextColor = colors.titleColor,
                            unfocusedTextColor = colors.titleColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = ::commitChecklistInput,
                        modifier = Modifier
                            .size(48.dp)
                            .background(colors.accentContainer, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Rounded.Add, "Add item", tint = colors.accentPrimary)
                    }
                }
            }

            if (isPreviewMode) {
                val rendered = remember(content, colors) {
                    MarkdownHelper.renderMarkdown(
                        raw = content.ifBlank { "_Nothing to preview yet._" },
                        accentColor = colors.accentPrimary,
                        mutedColor = colors.secondaryTextColor,
                        codeBackground = colors.accentContainer
                    )
                }
                Text(
                    text = rendered,
                    fontSize = bodySizeSp.sp,
                    lineHeight = (bodySizeSp * 1.55f).sp,
                    color = colors.contentColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 120.dp)
                )
            } else {
                BasicTextField(
                    value = contentField,
                    onValueChange = { next ->
                        if (next.text != content) {
                            recordContentChange(newContent = next.text)
                        }
                        contentField = next
                    },
                    textStyle = TextStyle(
                        fontSize = bodySizeSp.sp,
                        lineHeight = (bodySizeSp * 1.5f).sp,
                        color = colors.contentColor
                    ),
                    cursorBrush = SolidColor(colors.accentPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    decorationBox = { inner ->
                        if (contentField.text.isEmpty()) {
                            Text(
                                text = "Write your note… Supports **bold**, *italic*, ## heading, > quote, and • bullets.",
                                fontSize = bodySizeSp.sp,
                                lineHeight = (bodySizeSp * 1.5f).sp,
                                color = colors.secondaryTextColor.copy(alpha = 0.45f)
                            )
                        }
                        inner()
                    }
                )
            }
        }
    }

    if (showReminderDialog) {
        NoteReminderPickerDialog(
            currentReminderTime = reminderTime,
            onReminderSelected = { picked ->
                reminderTime = picked
                onToast("Reminder set")
            },
            onClearReminder = {
                reminderTime = null
                onToast("Reminder cleared")
            },
            onDismiss = { showReminderDialog = false },
            requestNotificationPermission = requestNotificationPermission
        )
    }
}

@Composable
private fun ToolbarIcon(
    icon: ImageVector,
    description: String,
    active: Boolean,
    activeTint: Color,
    inactiveTint: Color,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) activeTint.copy(alpha = 0.14f) else Color.Transparent)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (active) activeTint else inactiveTint,
            modifier = Modifier.size(20.dp)
        )
    }
}
