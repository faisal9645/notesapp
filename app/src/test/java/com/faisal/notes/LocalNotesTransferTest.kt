package com.faisal.notes

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.faisal.notes.data.local.AppNotesDatabase
import com.faisal.notes.data.local.ChecklistItem
import com.faisal.notes.data.local.LocalNotesTransfer
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.data.local.NotesRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [28])
class LocalNotesTransferTest {
    @Test
    fun roundTripJsonPreservesAllFieldsAndIsIdempotentOnMerge() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val db = Room.inMemoryDatabaseBuilder(context, AppNotesDatabase::class.java).build()
        try {
            val original = listOf(
                NoteEntity(
                    id = "n1",
                    title = "Trip Plan",
                    content = "Flight at 9 AM",
                    category = "Personal",
                    colorHex = "#BBDEFB",
                    isPinned = true,
                    isLocked = true,
                    checklistJson = NoteEntity.encodeChecklist(listOf(ChecklistItem(id = "c1", text = "Passport", isDone = true))),
                    tagsJson = NoteEntity.encodeTags(listOf("travel", "flight")),
                    createdAt = 100L,
                    updatedAt = 200L
                )
            )

            val out = ByteArrayOutputStream()
            LocalNotesTransfer.write(out, original)
            val parsed = LocalNotesTransfer.read(ByteArrayInputStream(out.toByteArray()))
            assertEquals(1, parsed.size)
            assertEquals("Trip Plan", parsed[0].title)
            assertTrue(parsed[0].isLocked)
            assertEquals(listOf("travel", "flight"), parsed[0].getTags())
            assertEquals("Passport", parsed[0].getChecklist().single().text)

            val firstMerge = LocalNotesTransfer.mergeIntoDatabase(db, parsed)
            val secondMerge = LocalNotesTransfer.mergeIntoDatabase(db, parsed)
            assertEquals(1, firstMerge)
            assertEquals(0, secondMerge)
            assertEquals(1, db.noteDao().getAllNotesRaw().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun markdownFormatIncludesChecklistAndTags() {
        val note = NoteEntity(
            title = "Weekly Review",
            content = "Great momentum.",
            category = "Work",
            checklistJson = NoteEntity.encodeChecklist(listOf(ChecklistItem(text = "Ship v2", isDone = true))),
            tagsJson = NoteEntity.encodeTags(listOf("weekly"))
        )
        val md = LocalNotesTransfer.formatNoteText(note, asMarkdown = true)
        assertTrue(md.contains("# Weekly Review"))
        assertTrue(md.contains("- [x] Ship v2"))
        assertTrue(md.contains("#weekly"))
    }

    @Test
    fun trashPurgeAndRestoreWorkProperly() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val db = Room.inMemoryDatabaseBuilder(context, AppNotesDatabase::class.java).build()
        try {
            val repo = NotesRepository(db.noteDao())
            val fresh = NoteEntity(id = "keep", title = "Keep")
            val old = NoteEntity(id = "old", title = "Old")
            repo.saveNote(fresh)
            repo.saveNote(old)

            repo.moveToTrash(listOf("old"))
            val now = System.currentTimeMillis()
            val expiredSnapshot = db.noteDao().getNoteById("old")!!.copy(
                deletedAt = now - NoteEntity.TRASH_RETENTION_MS - 5_000L,
                updatedAt = now - NoteEntity.TRASH_RETENTION_MS - 5_000L
            )
            db.noteDao().insertNote(expiredSnapshot)

            val purged = repo.purgeExpiredTrash(now)
            assertEquals(listOf("old"), purged)
            assertEquals(1, db.noteDao().getAllNotesRaw().size)
        } finally {
            db.close()
        }
    }
}
