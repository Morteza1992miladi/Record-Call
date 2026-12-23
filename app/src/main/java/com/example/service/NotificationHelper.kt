package com.example.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.CallRecording
import com.example.receiver.RecordingActionReceiver
import com.example.util.Formatters

object NotificationHelper {
    const val CHANNEL_RECORDING = "record_call_active"
    const val CHANNEL_SAVED = "record_call_saved"

    const val NOTIFICATION_ID_RECORDING = 1001
    const val NOTIFICATION_ID_SAVED_BASE = 2000

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val recordingChannel = NotificationChannel(
            CHANNEL_RECORDING,
            context.getString(R.string.notification_channel_recording),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notification_channel_recording_desc)
            setShowBadge(false)
        }

        val savedChannel = NotificationChannel(
            CHANNEL_SAVED,
            context.getString(R.string.notification_channel_saved),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_saved_desc)
        }

        manager.createNotificationChannel(recordingChannel)
        manager.createNotificationChannel(savedChannel)
    }

    fun buildActiveRecordingNotification(
        context: Context,
        title: String,
        subtitle: String
    ): Notification {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, RecordingActionReceiver::class.java).apply {
            action = RecordingActionReceiver.ACTION_STOP_RECORDING
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_RECORDING)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setColor(0xFFFF4B2B.toInt())
            .setContentIntent(openPending)
            .addAction(android.R.drawable.ic_media_pause, "توقف و ذخیره", stopPending)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun showCallSavedNotification(
        context: Context,
        recording: CallRecording,
        usePersianDigits: Boolean
    ) {
        if (!canPostNotifications(context)) return

        val playIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_PLAY_RECORDING_ID, recording.id)
        }
        val playPending = PendingIntent.getActivity(
            context,
            (recording.id % 10000).toInt() + 100,
            playIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val deleteIntent = Intent(context, RecordingActionReceiver::class.java).apply {
            action = RecordingActionReceiver.ACTION_DELETE_RECORDING
            putExtra(RecordingActionReceiver.EXTRA_RECORDING_ID, recording.id)
        }
        val deletePending = PendingIntent.getBroadcast(
            context,
            (recording.id % 10000).toInt() + 200,
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val durationStr = Formatters.formatDuration(recording.durationMillis, usePersianDigits)
        val sizeStr = Formatters.formatFileSize(recording.fileSizeBytes, usePersianDigits)

        val notification = NotificationCompat.Builder(context, CHANNEL_SAVED)
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setContentTitle("تماس ضبط و ذخیره شد")
            .setContentText("${recording.displayName} · $durationStr · $sizeStr")
            .setAutoCancel(true)
            .setColor(0xFFFF4B2B.toInt())
            .setContentIntent(playPending)
            .addAction(android.R.drawable.ic_media_play, "پخش", playPending)
            .addAction(android.R.drawable.ic_menu_delete, "حذف", deletePending)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_SAVED_BASE + (recording.id % 500).toInt(), notification)
        }
    }

    fun canPostNotifications(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
