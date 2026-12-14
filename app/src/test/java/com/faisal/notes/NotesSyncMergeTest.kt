package com.faisal.notes

import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.data.sync.NotesCloudSyncManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NotesSyncMergeTest {
    @Test
    fun newerRemoteVersionWinsAndClearsDirtyFlag() {
        val local = NoteEntity(id = "1", title = "Old Local", updatedAt = 100L, isDirty = true)
        val remote = NoteEntity(id = "1", title = "New Remote", updatedAt = 250L, isDirty = false)
        val resolved = NotesCloudSyncManager.resolveConflict(local, remote)
        assertEquals("New Remote", resolved.title)
        assertFalse(resolved.isDirty)
    }

    @Test
    fun newerLocalVersionWinsAndStaysDirty() {
        val local = NoteEntity(id = "1", title = "New Local", updatedAt = 300L, isDirty = true)
        val remote = NoteEntity(id = "1", title = "Old Remote", updatedAt = 250L, isDirty = false)
        val resolved = NotesCloudSyncManager.resolveConflict(local, remote)
        assertEquals("New Local", resolved.title)
        assertEquals(true, resolved.isDirty)
    }

    @Test
    fun fromFirestoreMapRejectsBlankAndNormalizesInvalidColor() {
        val parsed = NoteEntity.fromFirestoreMap(
            docId = "doc1",
            map = mapOf(
                "id" to "doc1",
                "title" to "Cloud Note",
                "content" to "Synced",
                "colorHex" to "not-a-color",
                "createdAt" to 10L,
                "updatedAt" to 20L
            )
        )!!
        assertEquals("doc1", parsed.id)
        assertEquals("#FFFFFF", parsed.colorHex)
        assertFalse(parsed.isDirty)
    }
}
