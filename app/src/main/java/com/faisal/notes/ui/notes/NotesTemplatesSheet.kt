package com.faisal.notes.ui.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.faisal.notes.data.local.ChecklistItem
import com.faisal.notes.data.local.NoteEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class NoteTemplate(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color
) {
    BLANK("Blank Note", "Start with a clean slate", Icons.Rounded.EditNote, Color(0xFF2563EB)),
    CHECKLIST("Checklist", "Track tasks with progress bar", Icons.Rounded.Checklist, Color(0xFF059669)),
    MEETING("Meeting Notes", "Agenda, key decisions & action items", Icons.Rounded.Groups, Color(0xFF7C3AED)),
    JOURNAL("Daily Journal", "Reflect on highlights & gratitude", Icons.AutoMirrored.Rounded.MenuBook, Color(0xFFD97706)),
    SHOPPING("Shopping List", "Quick categorized pantry run", Icons.Rounded.ShoppingCart, Color(0xFFE11D48)),
    PROJECT("Project Brief", "Goals, milestones & open questions", Icons.Rounded.RocketLaunch, Color(0xFF0284C7));

    fun buildDraft(defaultCategory: String, defaultColorHex: String): NoteEditorDraft {
        val today = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        return when (this) {
            BLANK -> NoteEditorDraft.fromDefaults(defaultCategory, defaultColorHex)
            CHECKLIST -> NoteEditorDraft(
                original = null,
                base = NoteEntity(
                    title = "",
                    category = "Lists",
                    colorHex = "#FFF9C4",
                    checklistJson = NoteEntity.encodeChecklist(listOf(ChecklistItem(text = "First item")))
                )
            )
            MEETING -> NoteEditorDraft(
                original = null,
                base = NoteEntity(
                    title = "Meeting — $today",
                    content = "# Attendees\n• \n\n# Agenda\n• \n\n# Key Decisions\n> \n",
                    category = "Work",
                    colorHex = "#BBDEFB",
                    checklistJson = NoteEntity.encodeChecklist(
                        listOf(
                            ChecklistItem(text = "Follow up on action item 1"),
                            ChecklistItem(text = "Share recap notes")
                        )
                    ),
                    tagsJson = NoteEntity.encodeTags(listOf("meeting", "work"))
                )
            )
            JOURNAL -> NoteEditorDraft(
                original = null,
                base = NoteEntity(
                    title = "Journal — $today",
                    content = "## Highlight of the day\n\n\n## Grateful for\n• \n• \n\n## Tomorrow's focus\n",
                    category = "Journal",
                    colorHex = "#F8BBD0",
                    tagsJson = NoteEntity.encodeTags(listOf("journal", "daily"))
                )
            )
            SHOPPING -> NoteEditorDraft(
                original = null,
                base = NoteEntity(
                    title = "Shopping List",
                    category = "Lists",
                    colorHex = "#C8E6C9",
                    checklistJson = NoteEntity.encodeChecklist(
                        listOf(
                            ChecklistItem(text = "Produce"),
                            ChecklistItem(text = "Dairy / Eggs"),
                            ChecklistItem(text = "Pantry staples")
                        )
                    ),
                    tagsJson = NoteEntity.encodeTags(listOf("shopping"))
                )
            )
            PROJECT -> NoteEditorDraft(
                original = null,
                base = NoteEntity(
                    title = "Project Brief",
                    content = "## Goal\n\n\n## Scope\n• \n\n## Milestones\n• Phase 1: \n• Phase 2: \n\n## Open Questions\n> \n",
                    category = "Ideas",
                    colorHex = "#E1BEE7",
                    tagsJson = NoteEntity.encodeTags(listOf("project", "planning"))
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesTemplatesSheet(
    onSelect: (NoteTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Create from template",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Start fast with structured layouts and checklists.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))

            NoteTemplate.entries.forEach { template ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(template) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(template.tint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = template.icon,
                                contentDescription = null,
                                tint = template.tint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = template.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = template.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
