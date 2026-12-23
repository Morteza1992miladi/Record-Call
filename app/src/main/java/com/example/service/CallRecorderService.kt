package com.example.service

import android.Manifest
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.CallLog
import androidx.core.content.ContextCompat
import com.example.RecordCallApp
import com.example.data.model.AudioSourceOption
import com.example.data.model.AutoRecordRule
import com.example.data.model.CallDirection
import com.example.data.model.CallRecording
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ActiveRecordingState(
    val isRecording: Boolean = false,
    val isManualMemo: Boolean = false,
    val direction: CallDirection = CallDirection.MEMO,
    val phoneNumber: String = "",
    val contactName: String = "",
    val elapsedMillis: Long = 0L,
    val amplitudeNormalized: Float = 0f,
    val waveformHistory: List<Float> = emptyList(),
    val formatBadge: String = "",
    val activeSourceLabel: String = "",
    val fallbackNotice: Boolean = false
)

sealed interface RecorderEvent {
    data class Saved(val recording: CallRecording) : RecorderEvent
    data class SkippedShort(val seconds: Int) : RecorderEvent
    data class Error(val message: String) : RecorderEvent
}

class CallRecorderService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var engine: CallRecorderEngine
    private var meterJob: Job? = null
    private var delayedStartJob: Job? = null

    private var isPreparing: Boolean = false
    private var currentDirection: CallDirection = CallDirection.MEMO
    private var currentPhoneNumber: String = ""
    private var currentContactName: String = ""
    private var isCurrentManual: Boolean = false
    private var currentSourceOption: AudioSourceOption = AudioSourceOption.VOICE_RECOGNITION
    private var startedWallMillis: Long = 0L
    private var startedElapsedRealtime: Long = 0L
    private var didEnableSpeakerphone: Boolean = false
    private var previousSpeakerphoneOn: Boolean = false

    override fun onCreate() {
        super.onCreate()
        engine = CallRecorderEngine(applicationContext)
        NotificationHelper.createChannels(applicationContext)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_CALL_RECORD -> {
                val direction = CallDirection.fromCode(
                    intent.getStringExtra(EXTRA_DIRECTION) ?: CallDirection.INCOMING.code
                )
                val phone = intent.getStringExtra(EXTRA_PHONE_NUMBER).orEmpty()
                handleStartCallRecording(direction, phone)
            }
            ACTION_UPDATE_CALLER_NUMBER -> {
                val phone = intent.getStringExtra(EXTRA_PHONE_NUMBER).orEmpty().trim()
                if (phone.isNotBlank() && currentPhoneNumber.isBlank()) {
                    currentPhoneNumber = phone
                    serviceScope.launch {
                        val app = application as RecordCallApp
                        val name = app.recordingRepository.lookupContactName(phone)
                        if (name.isNotBlank()) currentContactName = name
                        _activeState.value = _activeState.value.copy(
                            phoneNumber = currentPhoneNumber,
                            contactName = currentContactName
                        )
                    }
                }
            }
            ACTION_START_MANUAL_RECORD -> {
                handleStartManualRecording()
            }
            ACTION_STOP_RECORD -> {
                handleStopAndSave()
            }
            ACTION_CANCEL_RECORD -> {
                handleCancelAndDiscard()
            }
        }
        return START_NOT_STICKY
    }

    private fun handleStartCallRecording(direction: CallDirection, phoneNumber: String) {
        if (engine.isRecording || isPreparing) return
        isPreparing = true
        delayedStartJob?.cancel()

        val app = application as RecordCallApp
        val notif = NotificationHelper.buildActiveRecordingNotification(
            context = this,
            title = "آماده‌سازی ضبط تماس...",
            subtitle = if (phoneNumber.isNotBlank()) phoneNumber else "در حال اتصال صدا"
        )
        if (!startForegroundSafely(notif)) {
            isPreparing = false
            _events.tryEmit(RecorderEvent.Error("سیستم اجازه شروع ضبط در پس‌زمینه را نداد"))
            stopSelfCleanly()
            return
        }

        delayedStartJob = serviceScope.launch {
            try {
                val settings = app.settingsRepository.getCurrentSettings()
                if (!settings.autoRecordEnabled) {
                    stopSelfCleanly()
                    return@launch
                }

                val resolvedPhone = phoneNumber.ifBlank { queryLatestCallLogNumber() }
                val contactName = app.recordingRepository.lookupContactName(resolvedPhone)
                val isUnknown = contactName.isBlank()

                val shouldRecord = when (settings.autoRecordRule) {
                    AutoRecordRule.ALL_CALLS -> true
                    AutoRecordRule.UNKNOWN_ONLY -> isUnknown
                    AutoRecordRule.INCOMING_ONLY -> direction == CallDirection.INCOMING
                    AutoRecordRule.OUTGOING_ONLY -> direction == CallDirection.OUTGOING
                }
                if (!shouldRecord) {
                    stopSelfCleanly()
                    return@launch
                }

                if (settings.startDelaySeconds > 0) {
                    delay(settings.startDelaySeconds * 1000L)
                }

                beginRecordingInternal(
                    direction = direction,
                    phoneNumber = resolvedPhone,
                    contactName = contactName,
                    isManualMemo = false
                )
            } finally {
                isPreparing = false
            }
        }
    }

    private fun handleStartManualRecording() {
        if (engine.isRecording || isPreparing) return
        isPreparing = true
        delayedStartJob?.cancel()

        val notif = NotificationHelper.buildActiveRecordingNotification(
            context = this,
            title = "در حال ضبط صوتی...",
            subtitle = "ریکورد کال فعال است"
        )
        if (!startForegroundSafely(notif)) {
            isPreparing = false
            _events.tryEmit(RecorderEvent.Error("امکان شروع سرویس ضبط وجود ندارد"))
            stopSelfCleanly()
            return
        }

        serviceScope.launch {
            try {
                beginRecordingInternal(
                    direction = CallDirection.MEMO,
                    phoneNumber = "",
                    contactName = "",
                    isManualMemo = true
                )
            } finally {
                isPreparing = false
            }
        }
    }

    private suspend fun beginRecordingInternal(
        direction: CallDirection,
        phoneNumber: String,
        contactName: String,
        isManualMemo: Boolean
    ) {
        val app = application as RecordCallApp
        val settings = app.settingsRepository.getCurrentSettings()
        val preset = settings.formatPreset
        val tempFile = app.storageManager.createTempRecordingFile(preset.extension)

        val result = engine.startRecording(
            outputFile = tempFile,
            preset = preset,
            preferredSource = settings.audioSource,
            isManualMemo = isManualMemo
        )

        result.onSuccess { info ->
            currentDirection = direction
            currentPhoneNumber = phoneNumber
            currentContactName = contactName
            isCurrentManual = isManualMemo
            currentSourceOption = info.usedAudioSource
            startedWallMillis = info.startedAtMillis
            startedElapsedRealtime = SystemClock.elapsedRealtime()

            if (!isManualMemo && settings.autoSpeakerphoneHint) {
                enableSpeakerphoneSafely()
            }

            val title = when {
                isManualMemo -> "در حال ضبط یادداشت صوتی"
                contactName.isNotBlank() -> "در حال ضبط: $contactName"
                phoneNumber.isNotBlank() -> "در حال ضبط: $phoneNumber"
                else -> "در حال ضبط تماس"
            }
            val notif = NotificationHelper.buildActiveRecordingNotification(
                context = this@CallRecorderService,
                title = title,
                subtitle = "${preset.badgeLabel} · ذخیره در ${settings.folderName}"
            )
            startForegroundSafely(notif)

            _activeState.value = ActiveRecordingState(
                isRecording = true,
                isManualMemo = isManualMemo,
                direction = direction,
                phoneNumber = phoneNumber,
                contactName = contactName,
                elapsedMillis = 0L,
                amplitudeNormalized = 0.08f,
                waveformHistory = List(36) { 0.06f },
                formatBadge = preset.badgeLabel,
                activeSourceLabel = info.usedAudioSource.titleFa,
                fallbackNotice = info.fallbackApplied
            )
            startMeteringLoop()
        }.onFailure { err ->
            _events.tryEmit(
                RecorderEvent.Error(err.localizedMessage ?: "امکان دسترسی به میکروفون وجود ندارد")
            )
            stopSelfCleanly()
        }
    }

    private fun startMeteringLoop() {
        meterJob?.cancel()
        meterJob = serviceScope.launch {
            while (isActive && engine.isRecording) {
                val ampRaw = engine.getMaxAmplitude()
                val normalized = (ampRaw / 22000f).coerceIn(0.05f, 1f)
                val elapsed = (SystemClock.elapsedRealtime() - startedElapsedRealtime).coerceAtLeast(0L)
                val current = _activeState.value
                val nextHistory = current.waveformHistory.drop(1) + normalized
                _activeState.value = current.copy(
                    elapsedMillis = elapsed,
                    amplitudeNormalized = normalized,
                    waveformHistory = nextHistory
                )
                delay(120L)
            }
        }
    }

    private fun handleStopAndSave() {
        isPreparing = false
        delayedStartJob?.cancel()
        meterJob?.cancel()

        if (!engine.isRecording) {
            stopSelfCleanly()
            return
        }

        val elapsedRealtimeMs = if (startedElapsedRealtime > 0L) {
            (SystemClock.elapsedRealtime() - startedElapsedRealtime).coerceAtLeast(0L)
        } else 0L
        val (tempFile, engineElapsed) = engine.stopRecording()
        restoreSpeakerphoneSafely()
        val elapsedMillis = if (elapsedRealtimeMs > 0L) elapsedRealtimeMs else engineElapsed

        val direction = currentDirection
        val capturedPhone = currentPhoneNumber
        val capturedContact = currentContactName
        val manual = isCurrentManual
        val usedSource = currentSourceOption
        val timestamp = startedWallMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
        startedElapsedRealtime = 0L
        startedWallMillis = 0L

        _activeState.value = ActiveRecordingState()

        serviceScope.launch {
            val app = application as RecordCallApp
            val settings = app.settingsRepository.getCurrentSettings()
            val minSeconds = if (manual) 1 else settings.minDurationSeconds

            if (tempFile == null || !tempFile.exists() || tempFile.length() == 0L) {
                _events.tryEmit(RecorderEvent.Error("فایل صوتی ایجاد نشد"))
                stopSelfCleanly()
                return@launch
            }

            if (elapsedMillis < minSeconds * 1000L) {
                runCatching { tempFile.delete() }
                _events.tryEmit(RecorderEvent.SkippedShort(minSeconds))
                stopSelfCleanly()
                return@launch
            }

            // On Android 10-14 MIUI/HyperOS outgoing calls often omit number in broadcast;
            // fetch from CallLog right after call ends if permitted.
            val finalPhone = if (!manual && capturedPhone.isBlank()) {
                delay(400L)
                queryLatestCallLogNumber(afterTimestampMillis = timestamp - 15_000L)
            } else capturedPhone

            val finalContact = if (capturedContact.isNotBlank()) {
                capturedContact
            } else {
                app.recordingRepository.lookupContactName(finalPhone)
            }

            val preset = settings.formatPreset
            val fileName = app.storageManager.buildFileName(
                settings = settings,
                direction = direction,
                contactName = finalContact,
                phoneNumber = finalPhone,
                timestampMillis = timestamp,
                preset = preset
            )

            val saved = app.storageManager.saveRecordingToFolder(
                tempFile = tempFile,
                fileName = fileName,
                mimeType = preset.mimeType,
                settings = settings
            )

            if (saved != null) {
                val title = when {
                    manual -> "یادداشت صوتی"
                    finalContact.isNotBlank() -> finalContact
                    finalPhone.isNotBlank() -> finalPhone
                    direction == CallDirection.INCOMING -> "تماس ورودی"
                    else -> "تماس خروجی"
                }
                val entity = CallRecording(
                    title = title,
                    phoneNumber = finalPhone,
                    contactName = finalContact,
                    direction = direction.code,
                    timestampMillis = timestamp,
                    durationMillis = elapsedMillis,
                    fileSizeBytes = saved.fileSizeBytes,
                    fileName = saved.fileName,
                    contentUri = saved.contentUri.toString(),
                    folderPath = saved.folderPath,
                    mimeType = preset.mimeType,
                    formatLabel = preset.badgeLabel,
                    bitrateKbps = preset.bitrateKbps,
                    sampleRateHz = preset.sampleRateHz,
                    audioSourceLabel = usedSource.titleFa
                )
                val insertedId = app.recordingRepository.insert(entity)
                val fullRecord = entity.copy(id = insertedId)

                app.recordingRepository.applyAutoDelete(settings.autoDeletePolicy)

                if (settings.showPostCallNotification && !manual) {
                    NotificationHelper.showCallSavedNotification(
                        context = this@CallRecorderService,
                        recording = fullRecord,
                        usePersianDigits = settings.usePersianDigits
                    )
                }
                _events.tryEmit(RecorderEvent.Saved(fullRecord))
            } else {
                _events.tryEmit(RecorderEvent.Error("خطا در ذخیره فایل در پوشه فایل منیجر"))
            }

            stopSelfCleanly()
        }
    }

    private suspend fun queryLatestCallLogNumber(afterTimestampMillis: Long = 0L): String =
        withContext(Dispatchers.IO) {
            val hasPerm = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.READ_CALL_LOG
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPerm) return@withContext ""

            runCatching {
                val projection = arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.DATE)
                val selection = if (afterTimestampMillis > 0L) "${CallLog.Calls.DATE} >= ?" else null
                val args = if (afterTimestampMillis > 0L) arrayOf(afterTimestampMillis.toString()) else null
                contentResolver.query(
                    CallLog.Calls.CONTENT_URI,
                    projection,
                    selection,
                    args,
                    "${CallLog.Calls.DATE} DESC"
                )?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0).orEmpty().trim() else ""
                }.orEmpty()
            }.getOrDefault("")
        }

    private fun handleCancelAndDiscard() {
        isPreparing = false
        delayedStartJob?.cancel()
        meterJob?.cancel()
        engine.cancelRecording()
        restoreSpeakerphoneSafely()
        startedElapsedRealtime = 0L
        startedWallMillis = 0L
        _activeState.value = ActiveRecordingState()
        stopSelfCleanly()
    }

    private fun enableSpeakerphoneSafely() {
        runCatching {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val speaker = am.availableCommunicationDevices
                    .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                if (speaker != null && am.communicationDevice?.type != AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
                    didEnableSpeakerphone = am.setCommunicationDevice(speaker)
                }
            } else {
                @Suppress("DEPRECATION")
                previousSpeakerphoneOn = am.isSpeakerphoneOn
                if (!previousSpeakerphoneOn) {
                    @Suppress("DEPRECATION")
                    am.isSpeakerphoneOn = true
                    didEnableSpeakerphone = true
                }
            }
        }
    }

    private fun restoreSpeakerphoneSafely() {
        if (!didEnableSpeakerphone) return
        didEnableSpeakerphone = false
        runCatching {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                am.clearCommunicationDevice()
            } else {
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = previousSpeakerphoneOn
            }
        }
    }

    private fun startForegroundSafely(notification: android.app.Notification): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                startForeground(
                    NotificationHelper.NOTIFICATION_ID_RECORDING,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                )
            } else {
                startForeground(NotificationHelper.NOTIFICATION_ID_RECORDING, notification)
            }
            true
        }.getOrDefault(false)
    }

    private fun stopSelfCleanly() {
        isPreparing = false
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        isPreparing = false
        meterJob?.cancel()
        delayedStartJob?.cancel()
        if (engine.isRecording) {
            engine.cancelRecording()
            _activeState.value = ActiveRecordingState()
        }
        restoreSpeakerphoneSafely()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_CALL_RECORD = "com.example.action.START_CALL_RECORD"
        const val ACTION_UPDATE_CALLER_NUMBER = "com.example.action.UPDATE_CALLER_NUMBER"
        const val ACTION_START_MANUAL_RECORD = "com.example.action.START_MANUAL_RECORD"
        const val ACTION_STOP_RECORD = "com.example.action.STOP_RECORD"
        const val ACTION_CANCEL_RECORD = "com.example.action.CANCEL_RECORD"

        const val EXTRA_DIRECTION = "extra_direction"
        const val EXTRA_PHONE_NUMBER = "extra_phone_number"

        private val _activeState = MutableStateFlow(ActiveRecordingState())
        val activeState: StateFlow<ActiveRecordingState> = _activeState.asStateFlow()

        private val _events = MutableSharedFlow<RecorderEvent>(extraBufferCapacity = 8)
        val events: SharedFlow<RecorderEvent> = _events.asSharedFlow()

        fun startCallRecording(context: Context, direction: CallDirection, phoneNumber: String) {
            val intent = Intent(context, CallRecorderService::class.java).apply {
                action = ACTION_START_CALL_RECORD
                putExtra(EXTRA_DIRECTION, direction.code)
                putExtra(EXTRA_PHONE_NUMBER, phoneNumber)
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun updateCallerNumber(context: Context, phoneNumber: String) {
            val intent = Intent(context, CallRecorderService::class.java).apply {
                action = ACTION_UPDATE_CALLER_NUMBER
                putExtra(EXTRA_PHONE_NUMBER, phoneNumber)
            }
            runCatching { context.startService(intent) }
        }

        fun startManualRecording(context: Context) {
            val intent = Intent(context, CallRecorderService::class.java).apply {
                action = ACTION_START_MANUAL_RECORD
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun stopRecording(context: Context) {
            val intent = Intent(context, CallRecorderService::class.java).apply {
                action = ACTION_STOP_RECORD
            }
            runCatching { context.startService(intent) }
        }

        fun cancelRecording(context: Context) {
            val intent = Intent(context, CallRecorderService::class.java).apply {
                action = ACTION_CANCEL_RECORD
            }
            runCatching { context.startService(intent) }
        }
    }
}
