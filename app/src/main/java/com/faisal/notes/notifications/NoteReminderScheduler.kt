package com.faisal.notes.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.faisal.notes.data.local.NoteEntity
import com.faisal.notes.data.local.NotesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

object NoteReminderScheduler {
    private const val TAG = "NoteReminderScheduler"

    fun schedule(
        context: Context,
        noteId: String,
        title: String,
        content: String,
        reminderTimeMillis: Long
    ) {
        if (reminderTimeMillis <= System.currentTimeMillis()) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, NoteReminderReceiver::class.java).apply {
            action = NoteReminderReceiver.ACTION_FIRE_REMINDER
            data = Uri.parse("faisalnotes://reminder/$noteId")
            putExtra(NoteReminderReceiver.EXTRA_NOTE_ID, noteId)
            putExtra(NoteReminderReceiver.EXTRA_NOTE_TITLE, title)
            putExtra(NoteReminderReceiver.EXTRA_NOTE_CONTENT, content)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            noteId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTimeMillis, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTimeMillis, pendingIntent)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTimeMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Exact alarm denied, falling back to inexact alarm", e)
            runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTimeMillis, pendingIntent) }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to schedule reminder for $noteId", e)
        }
    }

    fun scheduleForNote(context: Context, note: NoteEntity) {
        val reminder = note.reminderTime
        if (!note.isDeleted && reminder != null && reminder > System.currentTimeMillis()) {
            val preview = note.content.ifBlank {
                val count = note.getChecklist().size
                if (count > 0) "$count checklist items" else ""
            }
            schedule(context, note.id, note.title, preview, reminder)
        } else {
            cancel(context, note.id)
        }
    }

    fun cancel(context: Context, noteId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, NoteReminderReceiver::class.java).apply {
            action = NoteReminderReceiver.ACTION_FIRE_REMINDER
            data = Uri.parse("faisalnotes://reminder/$noteId")
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            noteId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        NotificationHelper.cancelReminderNotification(context, noteId)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun rescheduleAll(context: Context, repository: NotesRepository): Job {
        return CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val upcoming = repository.getUpcomingReminders()
                upcoming.forEach { note -> scheduleForNote(context, note) }
            }.onFailure { Log.w(TAG, "Failed to reschedule reminders", it) }
        }
    }
}
