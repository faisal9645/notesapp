package com.faisal.notes.ui.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.ui.components.softShadow
import com.faisal.notes.ui.theme.LocalAccentTheme
import com.faisal.notes.ui.theme.LocalAmoledBlack
import com.faisal.notes.ui.theme.NoteCardPalette
import com.faisal.notes.ui.theme.isAppInDark
import com.faisal.notes.util.DateTimeFormatter
import com.faisal.notes.util.MarkdownHelper

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun NoteCard(
    note: NoteEntity,
    searchQuery: String,
    compact: Boolean,
    isTrashView: Boolean,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleSelect: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleChecklistItem: (itemId: String, isDone: Boolean) -> Unit,
    onDuplicate: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    val isDark = isAppInDark()
    val isAmoled = LocalAmoledBlack.current
    val accent = LocalAccentTheme.current
    val colors = remember(note.colorHex, isDark, isAmoled, accent) {
        NoteCardPalette.resolve(note.colorHex, isDark, isAmoled, accent)
    }
    val checklist = remember(note.checklistJson) { note.getChecklist() }
    val tags = remember(note.tagsJson) { note.getTags() }
    val totalItems = checklist.size
    val doneItems = checklist.count { it.isDone }
    val progress = if (totalItems > 0) doneItems.toFloat() / totalItems else 0f

    val previewText = remember(note.content) { MarkdownHelper.plainPreview(note.content) }
    val highlightBg = colors.accentPrimary.copy(alpha = if (isDark) 0.35f else 0.22f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(
                elevation = if (isSelected) 10.dp else if (note.isPinned) 5.dp else 2.dp,
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) colors.accentPrimary.copy(alpha = 0.22f) else Color.Black.copy(alpha = if (isDark) 0.28f else 0.06f)
            )
            .combinedClickable(
                onClick = { if (isSelectionMode) onToggleSelect() else onClick() },
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.containerColor),
        border = BorderStroke(
            width = if (isSelected) 2.dp else if (note.isPinned) 1.4.dp else 1.dp,
            color = when {
                isSelected -> colors.accentPrimary
                note.isPinned -> colors.accentPrimary.copy(alpha = 0.55f)
                else -> colors.borderColor
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) 12.dp else 15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.accentContainer
                    ) {
                        Text(
                            text = note.category,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.badgeText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (note.isLocked) {
                        Surface(
                            shape = CircleShape,
                            color = colors.accentContainer,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = colors.accentPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSelectionMode) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) colors.accentPrimary else Color.Transparent)
                                .border(
                                    width = if (isSelected) 0.dp else 1.8.dp,
                                    color = if (isSelected) colors.accentPrimary else colors.borderColor,
                                    shape = CircleShape
                                )
                                .clickable { onToggleSelect() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    } else {
                        if (note.isPinned && !isTrashView) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = colors.accentPrimary,
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .size(15.dp)
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "More actions",
                                    tint = colors.secondaryTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                if (isTrashView) {
                                    DropdownMenuItem(
                                        text = { Text("Restore") },
                                        leadingIcon = { Icon(Icons.Outlined.RestoreFromTrash, null) },
                                        onClick = { showMenu = false; onRestore() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete forever", color = MaterialTheme.colorScheme.error) },
                                        leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                        onClick = { showMenu = false; onDelete() }
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = { Text(if (note.isPinned) "Unpin" else "Pin to top") },
                                        leadingIcon = {
                                            Icon(if (note.isPinned) Icons.Outlined.PushPin else Icons.Filled.PushPin, null)
                                        },
                                        onClick = { showMenu = false; onTogglePin() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (note.isArchived) "Unarchive" else "Archive") },
                                        leadingIcon = {
                                            Icon(if (note.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive, null)
                                        },
                                        onClick = { showMenu = false; onToggleArchive() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (note.isLocked) "Unlock note" else "Lock note") },
                                        leadingIcon = {
                                            Icon(if (note.isLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock, null)
                                        },
                                        onClick = { showMenu = false; onToggleLock() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Select") },
                                        leadingIcon = { Icon(Icons.Outlined.CheckCircle, null) },
                                        onClick = { showMenu = false; onLongClick() }
                                    )
                                    if (!note.isLocked) {
                                        DropdownMenuItem(
                                            text = { Text("Duplicate") },
                                            leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                                            onClick = { showMenu = false; onDuplicate() }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Share") },
                                            leadingIcon = { Icon(Icons.Outlined.Share, null) },
                                            onClick = { showMenu = false; onShare() }
                                        )
                                    }
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text("Move to Trash", color = MaterialTheme.colorScheme.error) },
                                        leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                        onClick = { showMenu = false; onDelete() }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (note.title.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = MarkdownHelper.highlightQuery(note.title, searchQuery, highlightBg, colors.titleColor),
                    fontSize = if (compact) 14.5.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (note.isLocked) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.accentContainer.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.accentPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Locked content — tap to unlock",
                        fontSize = 12.sp,
                        color = colors.secondaryTextColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                if (previewText.isNotBlank() && !compact) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = MarkdownHelper.highlightQuery(previewText, searchQuery, highlightBg, colors.titleColor),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = colors.contentColor,
                        maxLines = if (checklist.isNotEmpty()) 2 else 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (checklist.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(9.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$doneItems/$totalItems done",
                            fontSize = 11.sp,
                            color = colors.secondaryTextColor,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontSize = 11.sp,
                            color = colors.accentPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = colors.accentPrimary,
                        trackColor = colors.accentContainer
                    )
                    if (!compact) {
                        Spacer(modifier = Modifier.height(7.dp))
                        checklist.take(4).forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(enabled = !isSelectionMode && !isTrashView) {
                                        onToggleChecklistItem(item.id, !item.isDone)
                                    }
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (item.isDone) colors.accentPrimary else Color.Transparent)
                                        .border(
                                            width = 1.2.dp,
                                            color = if (item.isDone) colors.accentPrimary else colors.borderColor,
                                            shape = RoundedCornerShape(4.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (item.isDone) {
                                        Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(11.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = MarkdownHelper.highlightQuery(item.text, searchQuery, highlightBg, colors.titleColor),
                                    fontSize = 12.5.sp,
                                    color = if (item.isDone) colors.secondaryTextColor else colors.titleColor,
                                    textDecoration = if (item.isDone) TextDecoration.LineThrough else null,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (checklist.size > 4) {
                            Text(
                                text = "+${checklist.size - 4} more",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.accentPrimary,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                    }
                }
            }

            if (tags.isNotEmpty() && !compact) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tags.take(4).forEach { tag ->
                        Text(
                            text = "#$tag",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.secondaryTextColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.borderColor.copy(alpha = if (isDark) 0.35f else 0.45f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (note.reminderTime != null && !isTrashView) {
                val isPast = note.isReminderPast()
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPast) colors.borderColor.copy(alpha = 0.4f) else colors.accentContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isPast) Icons.Outlined.NotificationsOff else Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (isPast) colors.secondaryTextColor else colors.accentPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = DateTimeFormatter.formatReminder(note.reminderTime) + if (isPast) " • Due" else "",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPast) colors.secondaryTextColor else colors.accentPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTrashView) {
                        val days = DateTimeFormatter.daysLeftInTrash(note.deletedAt, NoteEntity.TRASH_RETENTION_MS)
                        "Deletes in ${days}d"
                    } else {
                        DateTimeFormatter.formatCompactDate(note.updatedAt)
                    },
                    fontSize = 10.5.sp,
                    color = colors.secondaryTextColor
                )
            }
        }
    }
}
