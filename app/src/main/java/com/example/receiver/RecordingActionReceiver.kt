package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.RecordCallApp
import com.example.service.CallRecorderService
import com.example.service.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RecordingActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_STOP_RECORDING -> {
                CallRecorderService.stopRecording(context)
            }
            ACTION_DELETE_RECORDING -> {
                val id = intent.getLongExtra(EXTRA_RECORDING_ID, -1L)
                if (id > 0L) {
                    NotificationManagerCompat.from(context)
                        .cancel(NotificationHelper.NOTIFICATION_ID_SAVED_BASE + (id % 500).toInt())
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val app = context.applicationContext as? RecordCallApp
                            app?.recordingRepository?.deleteById(id)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_STOP_RECORDING = "com.example.action.NOTIF_STOP_RECORDING"
        const val ACTION_DELETE_RECORDING = "com.example.action.NOTIF_DELETE_RECORDING"
        const val EXTRA_RECORDING_ID = "extra_recording_id"
    }
}
