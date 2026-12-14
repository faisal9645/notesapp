package com.faisal.notes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE isDeleted = 0 AND isArchived = 0 ORDER BY isPinned DESC, updatedAt DESC")
    fun observeActiveNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE isDeleted = 0 AND isArchived = 1 ORDER BY isPinned DESC, updatedAt DESC")
    fun observeArchivedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE isDeleted = 1 ORDER BY COALESCE(deletedAt, updatedAt) DESC")
    fun observeTrashedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE isDeleted = 0 ORDER BY id")
    suspend fun getAllNonDeletedForExport(): List<NoteEntity>

    @Query("SELECT * FROM notes ORDER BY id")
    suspend fun getAllNotesRaw(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE isDirty = 1")
    suspend fun getDirtyNotes(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: String): NoteEntity?

    @Query("SELECT * FROM notes WHERE id IN (:ids)")
    suspend fun getNotesByIds(ids: List<String>): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id IN (:ids)")
    suspend fun hardDeleteByIds(ids: List<String>)

    @Query("UPDATE notes SET isDeleted = 1, isPinned = 0, deletedAt = :now, updatedAt = :now, isDirty = 1 WHERE id IN (:ids)")
    suspend fun moveToTrash(ids: List<String>, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isDeleted = 0, deletedAt = NULL, updatedAt = :now, isDirty = 1 WHERE id IN (:ids)")
    suspend fun restoreFromTrash(ids: List<String>, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isArchived = :isArchived, isPinned = CASE WHEN :isArchived THEN 0 ELSE isPinned END, updatedAt = :now, isDirty = 1 WHERE id IN (:ids)")
    suspend fun setArchived(ids: List<String>, isArchived: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isPinned = :isPinned, updatedAt = :now, isDirty = 1 WHERE id IN (:ids)")
    suspend fun setPinned(ids: List<String>, isPinned: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isLocked = :isLocked, updatedAt = :now, isDirty = 1 WHERE id = :id")
    suspend fun setLocked(id: String, isLocked: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET colorHex = :colorHex, updatedAt = :now, isDirty = 1 WHERE id IN (:ids)")
    suspend fun setColor(ids: List<String>, colorHex: String, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET checklistJson = :checklistJson, updatedAt = :now, isDirty = 1 WHERE id = :id")
    suspend fun updateChecklist(id: String, checklistJson: String, now: Long = System.currentTimeMillis())

    @Transaction
    suspend fun updateChecklistItem(noteId: String, itemId: String, isDone: Boolean, moveDoneToBottom: Boolean) {
        val note = getNoteById(noteId) ?: return
        val items = note.getChecklist()
        val index = items.indexOfFirst { it.id == itemId }
        if (index < 0 || items[index].isDone == isDone) return
        val updated = items.toMutableList()
        updated[index] = items[index].copy(isDone = isDone)
        val sorted = if (moveDoneToBottom) {
            updated.filterNot { it.isDone } + updated.filter { it.isDone }
        } else {
            updated
        }
        // Keep updatedAt unchanged when just ticking an item so cards don't jump unexpectedly,
        // while marking dirty for cloud sync with a +1ms bump so remote devices pick up the check!
        updateChecklist(noteId, NoteEntity.encodeChecklist(sorted), now = maxOf(note.updatedAt, System.currentTimeMillis()))
    }

    @Query("UPDATE notes SET reminderTime = :reminderTime, updatedAt = :now, isDirty = 1 WHERE id = :id")
    suspend fun updateReminder(id: String, reminderTime: Long?, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isDirty = 0 WHERE id = :id AND updatedAt <= :syncedUpdatedAt")
    suspend fun markSynced(id: String, syncedUpdatedAt: Long)

    @Query("UPDATE notes SET isDirty = 1")
    suspend fun markAllDirty()

    @Query("SELECT * FROM notes WHERE isDeleted = 0 AND reminderTime IS NOT NULL AND reminderTime > :currentTime ORDER BY reminderTime ASC")
    suspend fun getUpcomingReminders(currentTime: Long = System.currentTimeMillis()): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE isDeleted = 1 AND COALESCE(deletedAt, updatedAt) < :cutoff")
    suspend fun getExpiredTrashedNotes(cutoff: Long): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE isDeleted = 1")
    suspend fun getTrashedNotes(): List<NoteEntity>

    @Transaction
    suspend fun takeSnapshotAndTrash(ids: List<String>, now: Long = System.currentTimeMillis()): List<NoteEntity> {
        val snapshots = ids.chunked(900).flatMap { chunk -> getNotesByIds(chunk) }
        ids.chunked(900).forEach { chunk -> moveToTrash(chunk, now) }
        return snapshots
    }

    @Transaction
    suspend fun applyRemoteNotes(remoteNotes: List<NoteEntity>) {
        for (remote in remoteNotes) {
            val local = getNoteById(remote.id)
            if (local == null) {
                insertNote(remote.copy(isDirty = false))
            } else if (remote.updatedAt > local.updatedAt) {
                insertNote(remote.copy(isDirty = false))
            } else if (remote.updatedAt == local.updatedAt && !local.isDirty) {
                insertNote(remote.copy(isDirty = false))
            }
        }
    }
}
