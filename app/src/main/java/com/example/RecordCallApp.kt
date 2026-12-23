package com.example

import android.app.Application
import com.example.data.db.AppDatabase
import com.example.data.preferences.SettingsRepository
import com.example.data.repository.RecordingRepository
import com.example.data.storage.RecordingStorageManager
import com.example.service.NotificationHelper
import com.example.service.RecordingPlaybackManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class RecordCallApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { AppDatabase.getInstance(this) }
    val storageManager by lazy { RecordingStorageManager(this) }
    val settingsRepository by lazy { SettingsRepository(this) }
    val recordingRepository by lazy {
        RecordingRepository(this, database.recordingDao(), storageManager)
    }
    val playbackManager by lazy { RecordingPlaybackManager(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        // Automatically create the RecordCall folder in the phone's File Manager on first launch
        appScope.launch {
            val settings = settingsRepository.getCurrentSettings()
            storageManager.ensureDefaultFolderExists(settings.folderName)
            recordingRepository.applyAutoDelete(settings.autoDeletePolicy)
        }
    }
}
