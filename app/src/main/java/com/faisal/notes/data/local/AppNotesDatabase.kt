package com.faisal.notes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [NoteEntity::class], version = 4, exportSchema = false)
abstract class AppNotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        const val DATABASE_NAME = "notes_app.db"

        @Volatile
        private var INSTANCE: AppNotesDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN reminderTime INTEGER DEFAULT NULL")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notes_isArchived_isPinned_updatedAt " +
                        "ON notes (isArchived, isPinned, updatedAt)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notes_reminderTime ON notes (reminderTime)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN isLocked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN deletedAt INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE notes ADD COLUMN tagsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE notes ADD COLUMN isDirty INTEGER NOT NULL DEFAULT 1")
                db.execSQL("DROP INDEX IF EXISTS index_notes_isArchived_isPinned_updatedAt")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notes_active_pinned_updatedAt " +
                        "ON notes (isDeleted, isArchived, isPinned, updatedAt)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_notes_isDirty ON notes (isDirty)"
                )
            }
        }

        internal val starterNotes = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                for (note in defaultNotes()) {
                    db.execSQL(
                        "INSERT OR IGNORE INTO notes (" +
                            "id, title, content, category, colorHex, isPinned, isArchived, " +
                            "isLocked, isDeleted, deletedAt, checklistJson, tagsJson, " +
                            "reminderTime, createdAt, updatedAt, isDirty" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        arrayOf<Any?>(
                            note.id,
                            note.title,
                            note.content,
                            note.category,
                            note.colorHex,
                            if (note.isPinned) 1 else 0,
                            if (note.isArchived) 1 else 0,
                            if (note.isLocked) 1 else 0,
                            if (note.isDeleted) 1 else 0,
                            note.deletedAt,
                            note.checklistJson,
                            note.tagsJson,
                            note.reminderTime,
                            note.createdAt,
                            note.updatedAt,
                            if (note.isDirty) 1 else 0
                        )
                    )
                }
            }
        }

        fun getInstance(context: Context): AppNotesDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE?.let { return@synchronized it }
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppNotesDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .addCallback(starterNotes)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

private fun defaultNotes(): List<NoteEntity> {
    val now = System.currentTimeMillis()
    return listOf(
        NoteEntity(
            id = "welcome_checklist",
            title = "Welcome to Notes",
            content = "Your private, fast workspace for notes, checklists, and ideas. Swipe right to pin, swipe left to archive, or sign in with Google to sync across devices.",
            category = "Personal",
            colorHex = "#BBDEFB",
            isPinned = true,
            checklistJson = NoteEntity.encodeChecklist(
                listOf(
                    ChecklistItem(id = "w1", text = "Create your first note or checklist", isDone = false),
                    ChecklistItem(id = "w2", text = "Try **Markdown** preview inside the editor", isDone = false),
                    ChecklistItem(id = "w3", text = "Customize theme & accent color in Settings", isDone = false),
                    ChecklistItem(id = "w4", text = "Sign in with Google for cloud sync", isDone = false)
                )
            ),
            tagsJson = NoteEntity.encodeTags(listOf("guide", "welcome")),
            createdAt = now - 60_000L * 10,
            updatedAt = now - 60_000L * 10,
            isDirty = false
        ),
        NoteEntity(
            id = "sample_groceries",
            title = "Weekend Grocery List",
            content = "Market opens at 8 AM.",
            category = "Lists",
            colorHex = "#FFF9C4",
            isPinned = false,
            checklistJson = NoteEntity.encodeChecklist(
                listOf(
                    ChecklistItem(id = "g1", text = "Fresh avocados (3)", isDone = false),
                    ChecklistItem(id = "g2", text = "Sourdough bread", isDone = false),
                    ChecklistItem(id = "g3", text = "Greek yogurt", isDone = true),
                    ChecklistItem(id = "g4", text = "Cold brew coffee beans", isDone = false)
                )
            ),
            tagsJson = NoteEntity.encodeTags(listOf("shopping", "home")),
            createdAt = now - 3_600_000L * 4,
            updatedAt = now - 3_600_000L * 4,
            isDirty = false
        ),
        NoteEntity(
            id = "sample_sprint",
            title = "Project Kickoff Notes",
            content = "# Agenda\n• Review Q4 milestones and key owners\n• Confirm release window & QA checklist\n• Ship v2.0 design polish\n\n> Keep scope focused and launch early.",
            category = "Work",
            colorHex = "#C8E6C9",
            isPinned = false,
            tagsJson = NoteEntity.encodeTags(listOf("work", "planning")),
            createdAt = now - 86_400_000L,
            updatedAt = now - 86_400_000L,
            isDirty = false
        ),
        NoteEntity(
            id = "sample_reading",
            title = "Reading & Podcast Queue",
            content = "1. Designing Data-Intensive Applications\n2. Thinking in Systems\n3. The Art of Doing Science and Engineering\n4. Clean Craftsmanship",
            category = "Ideas",
            colorHex = "#E1BEE7",
            isPinned = false,
            tagsJson = NoteEntity.encodeTags(listOf("books", "learning")),
            createdAt = now - 86_400_000L * 2,
            updatedAt = now - 86_400_000L * 2,
            isDirty = false
        )
    )
}
