package com.faisal.notes

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.faisal.notes.notifications.NotificationHelper
import com.faisal.notes.ui.notes.NotesApp

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)
        setContent {
            NotesApp(activity = this)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        intent ?: return
        val noteId = intent.getStringExtra(NotificationHelper.EXTRA_OPEN_NOTE_ID)
        if (!noteId.isNullOrBlank()) {
            NotesApplication.instance.pendingNoteId.value = noteId
            intent.removeExtra(NotificationHelper.EXTRA_OPEN_NOTE_ID)
            return
        }
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
            if (!sharedText.isNullOrEmpty()) {
                NotesApplication.instance.pendingSharedText.value = sharedText
                intent.removeExtra(Intent.EXTRA_TEXT)
            }
        }
    }
}
