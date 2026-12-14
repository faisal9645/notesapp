package com.faisal.notes

import android.app.Application
import com.faisal.notes.data.auth.GoogleAuthManager
import com.faisal.notes.data.local.NotesPreferences
import com.faisal.notes.data.local.NotesRepository
import com.faisal.notes.data.sync.NotesCloudSyncManager
import com.faisal.notes.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow

class NotesApplication : Application() {
    lateinit var preferences: NotesPreferences
        private set
    lateinit var repository: NotesRepository
        private set
    lateinit var authManager: GoogleAuthManager
        private set
    lateinit var syncManager: NotesCloudSyncManager
        private set

    val pendingNoteId = MutableStateFlow<String?>(null)
    val pendingSharedText = MutableStateFlow<String?>(null)

    override fun onCreate() {
        super.onCreate()
        instance = this
        preferences = NotesPreferences.getInstance(this)
        repository = NotesRepository.getInstance(this)
        authManager = GoogleAuthManager.getInstance(this)
        syncManager = NotesCloudSyncManager.getInstance(this)
        NotificationHelper.ensureChannels(this)
    }

    companion object {
        lateinit var instance: NotesApplication
            private set
    }
}
