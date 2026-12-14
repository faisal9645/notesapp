package com.faisal.notes

import android.app.Application
import com.faisal.notes.data.local.LocalNotesTransfer
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.ui.notes.NoteDraftSnapshot
import com.faisal.notes.ui.notes.NoteEditorDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [28])
class NoteEditorDraftTest {
    @Test
    fun undoAndRedoRestoreTitleAndContent() {
        val draft = NoteEditorDraft(null)
        draft.recordContentChange(newTitle = "First", newContent = "Hello")
        draft.recordContentChange(newContent = "Hello World")
        assertTrue(draft.canUndo)

        draft.undo()
        assertEquals("Hello", draft.content)
        draft.undo()
        assertEquals("", draft.title)
        assertTrue(draft.canRedo)

        draft.redo()
        assertEquals("First", draft.title)
        assertEquals("Hello", draft.content)
    }

    @Test
    fun snapshotRoundTripKeepsPendingChecklistAndTags() {
        val draft = NoteEditorDraft(null).apply {
            title = "Draft"
            newChecklistInput = "Buy milk"
            newTagInput = "#home"
        }
        val adapter = LocalNotesTransfer.moshi.adapter(NoteDraftSnapshot::class.java)
        val restored = NoteEditorDraft.restore(adapter.fromJson(adapter.toJson(draft.snapshot()))!!)
        val saved = restored.noteToSave()!!
        assertEquals("Buy milk", saved.getChecklist().single().text)
        assertEquals(listOf("home"), saved.getTags())
    }

    @Test
    fun emptyDraftReturnsNullOnSave() {
        assertNull(NoteEditorDraft(null).noteToSave())
    }

    @Test
    fun checklistMoveReordersItemsSafely() {
        val draft = NoteEditorDraft(null).apply {
            newChecklistInput = "A"
            commitChecklistInput()
            newChecklistInput = "B"
            commitChecklistInput()
            newChecklistInput = "C"
            commitChecklistInput()
        }
        draft.moveChecklistItem(2, 0)
        assertEquals(listOf("C", "A", "B"), draft.checklistItems.map { it.text })
    }

    @Test
    fun firestoreMapContainsExactFifteenSchemaKeys() {
        val note = NoteEntity(id = "abc", title = "T", content = "C", colorHex = "#fff9c4")
        val map = note.toFirestoreMap()
        assertEquals(
            setOf(
                "id", "title", "content", "category", "colorHex",
                "isPinned", "isArchived", "isLocked", "isDeleted", "deletedAt",
                "checklistJson", "tagsJson", "reminderTime", "createdAt", "updatedAt"
            ),
            map.keys
        )
        assertEquals("#FFF9C4", map["colorHex"])
    }
}
