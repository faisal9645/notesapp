package com.faisal.notes.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.faisal.notes.data.local.NotesPreferences
import com.faisal.notes.data.local.NotesRepository
import com.faisal.notes.data.sync.NotesCloudSyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NoteReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getStringExtra(EXTRA_NOTE_ID) ?: return
        val title = intent.getStringExtra(EXTRA_NOTE_TITLE) ?: "Note Reminder"
        val content = intent.getStringExtra(EXTRA_NOTE_CONTENT) ?: ""

        when (intent.action) {
            ACTION_SNOOZE_REMINDER -> {
                val pending = goAsync()
                val newTime = System.currentTimeMillis() + 60L * 60L * 1000L
                NotificationHelper.cancelReminderNotification(context, noteId)
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val repo = NotesRepository.getInstance(context)
                        repo.updateReminder(noteId, newTime)
                        NoteReminderScheduler.schedule(context, noteId, title, content, newTime)
                        NotesCloudSyncManager.getInstance(context).pushNoteInBackground(noteId)
                    } finally {
                        pending.finish()
                    }
                }
            }
            ACTION_MARK_DONE -> {
                val pending = goAsync()
                NotificationHelper.cancelReminderNotification(context, noteId)
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val repo = NotesRepository.getInstance(context)
                        repo.updateReminder(noteId, null)
                        NotesCloudSyncManager.getInstance(context).pushNoteInBackground(noteId)
                    } finally {
                        pending.finish()
                    }
                }
            }
            else -> {
                val prefs = NotesPreferences.getInstance(context)
                if (!prefs.isRemindersEnabled()) return
                NotificationHelper.showNoteReminder(context, noteId, title, content)
            }
        }
    }

    companion object {
        const val ACTION_FIRE_REMINDER = "com.faisal.notes.ACTION_FIRE_REMINDER"
        const val ACTION_SNOOZE_REMINDER = "com.faisal.notes.ACTION_SNOOZE_REMINDER"
        const val ACTION_MARK_DONE = "com.faisal.notes.ACTION_MARK_DONE"
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_NOTE_TITLE = "extra_note_title"
        const val EXTRA_NOTE_CONTENT = "extra_note_content"
    }
}
