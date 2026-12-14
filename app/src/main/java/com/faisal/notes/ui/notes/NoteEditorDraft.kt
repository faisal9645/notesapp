package com.faisal.notes.ui.notes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.faisal.notes.data.local.ChecklistItem
import com.faisal.notes.data.local.NoteEntity
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class NoteDraftSnapshot(
    val note: NoteEntity,
    val existing: Boolean,
    val pendingItem: String,
    val pendingTag: String = ""
)

class NoteEditorDraft(
    val original: NoteEntity?,
    private val base: NoteEntity = original ?: NoteEntity(title = "")
) {
    var title by mutableStateOf(base.title)
    var content by mutableStateOf(base.content)
    var category by mutableStateOf(base.category)
    var colorHex by mutableStateOf(base.colorHex)
    var isPinned by mutableStateOf(base.isPinned)
    var isArchived by mutableStateOf(base.isArchived)
    var isLocked by mutableStateOf(base.isLocked)
    var reminderTime by mutableStateOf(base.reminderTime)
    var checklistItems by mutableStateOf(base.getChecklist())
    var tags by mutableStateOf(base.getTags())
    var newChecklistInput by mutableStateOf("")
    var newTagInput by mutableStateOf("")

    private val undoStack = mutableStateListOf<Pair<String, String>>()
    private val redoStack = mutableStateListOf<Pair<String, String>>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun recordContentChange(newTitle: String = title, newContent: String = content) {
        if (newTitle == title && newContent == content) return
        if (undoStack.size >= MAX_HISTORY) undoStack.removeAt(0)
        undoStack.add(title to content)
        redoStack.clear()
        title = newTitle
        content = newContent
    }

    fun undo() {
        val last = undoStack.removeLastOrNull() ?: return
        redoStack.add(title to content)
        title = last.first
        content = last.second
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.add(title to content)
        title = next.first
        content = next.second
    }

    fun snapshot(): NoteDraftSnapshot = NoteDraftSnapshot(
        note = base.copy(
            title = title,
            content = content,
            category = category,
            colorHex = colorHex,
            isPinned = isPinned,
            isArchived = isArchived,
            isLocked = isLocked,
            reminderTime = reminderTime,
            checklistJson = NoteEntity.encodeChecklist(checklistItems),
            tagsJson = NoteEntity.encodeTags(tags)
        ),
        existing = original != null,
        pendingItem = newChecklistInput,
        pendingTag = newTagInput
    )

    fun commitChecklistInput() {
        val text = newChecklistInput.trim()
        if (text.isNotEmpty()) {
            checklistItems = checklistItems + ChecklistItem(text = text)
            newChecklistInput = ""
        }
    }

    fun commitTagInput() {
        val clean = newTagInput.trim().removePrefix("#").trim()
        if (clean.isNotEmpty() && tags.none { it.equals(clean, ignoreCase = true) }) {
            tags = tags + clean.take(32)
        }
        newTagInput = ""
    }

    fun removeTag(tag: String) {
        tags = tags.filterNot { it.equals(tag, ignoreCase = true) }
    }

    fun moveChecklistItem(fromIndex: Int, toIndex: Int) {
        if (fromIndex !in checklistItems.indices || toIndex !in checklistItems.indices || fromIndex == toIndex) return
        val mutable = checklistItems.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        checklistItems = mutable
    }

    fun clearCompletedChecklistItems() {
        checklistItems = checklistItems.filterNot { it.isDone }
    }

    fun noteToSave(): NoteEntity? {
        commitChecklistInput()
        commitTagInput()
        if (title.isBlank() && content.isBlank() && checklistItems.isEmpty()) return null
        return base.copy(
            title = title.trim().ifBlank { "Untitled" },
            content = content,
            category = category.ifBlank { NoteEntity.DEFAULT_CATEGORY },
            colorHex = NoteEntity.normalizeColorHex(colorHex),
            isPinned = isPinned,
            isArchived = isArchived,
            isLocked = isLocked,
            isDeleted = false,
            deletedAt = null,
            reminderTime = reminderTime,
            checklistJson = NoteEntity.encodeChecklist(checklistItems),
            tagsJson = NoteEntity.encodeTags(tags),
            updatedAt = System.currentTimeMillis(),
            isDirty = true
        )
    }

    companion object {
        private const val MAX_HISTORY = 40

        fun restore(snapshot: NoteDraftSnapshot): NoteEditorDraft =
            NoteEditorDraft(
                original = snapshot.note.takeIf { snapshot.existing },
                base = snapshot.note
            ).apply {
                newChecklistInput = snapshot.pendingItem
                newTagInput = snapshot.pendingTag
            }

        fun fromDefaults(defaultCategory: String, defaultColorHex: String): NoteEditorDraft =
            NoteEditorDraft(
                original = null,
                base = NoteEntity(
                    title = "",
                    category = defaultCategory,
                    colorHex = NoteEntity.normalizeColorHex(defaultColorHex)
                )
            )
    }
}
