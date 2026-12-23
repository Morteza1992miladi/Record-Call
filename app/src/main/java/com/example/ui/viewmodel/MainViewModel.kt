package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RecordCallApp
import com.example.data.model.AudioFormatPreset
import com.example.data.model.AudioSourceOption
import com.example.data.model.AutoDeletePolicy
import com.example.data.model.AutoRecordRule
import com.example.data.model.CallDirection
import com.example.data.model.CallRecording
import com.example.data.model.RecordingFilter
import com.example.data.model.RecordingSort
import com.example.data.preferences.AppSettings
import com.example.service.ActiveRecordingState
import com.example.service.CallRecorderService
import com.example.service.PlaybackState
import com.example.service.RecorderEvent
import com.example.util.AppLockHasher
import com.example.util.DeviceHealthStatus
import com.example.util.XiaomiHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val allCount: Int = 0,
    val totalSizeBytes: Long = 0L,
    val filteredRecordings: List<CallRecording> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: RecordingFilter = RecordingFilter.ALL,
    val selectedSort: RecordingSort = RecordingSort.NEWEST,
    val isSyncing: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RecordCallApp
    private val settingsRepo = app.settingsRepository
    private val recordingRepo = app.recordingRepository
    private val storageManager = app.storageManager
    val playbackManager = app.playbackManager

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val activeRecording: StateFlow<ActiveRecordingState> = CallRecorderService.activeState
    val playbackState: StateFlow<PlaybackState> = playbackManager.state

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(RecordingFilter.ALL)
    private val _selectedSort = MutableStateFlow(RecordingSort.NEWEST)
    private val _isSyncing = MutableStateFlow(false)

    private val _deviceHealth = MutableStateFlow(XiaomiHelper.checkHealth(application))
    val deviceHealth: StateFlow<DeviceHealthStatus> = _deviceHealth.asStateFlow()

    private val _isPinUnlocked = MutableStateFlow(false)
    val isPinUnlocked: StateFlow<Boolean> = _isPinUnlocked.asStateFlow()

    private val _uiMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val uiMessages: SharedFlow<String> = _uiMessages.asSharedFlow()

    private val _expandedPlayerRecording = MutableStateFlow<CallRecording?>(null)
    val expandedPlayerRecording: StateFlow<CallRecording?> = _expandedPlayerRecording.asStateFlow()

    val homeState: StateFlow<HomeUiState> = combine(
        recordingRepo.allRecordings,
        _searchQuery,
        _selectedFilter,
        _selectedSort,
        _isSyncing
    ) { recordings, query, filter, sort, syncing ->
        val trimmed = query.trim().lowercase()
        val filtered = recordings.filter { rec ->
            val matchFilter = when (filter) {
                RecordingFilter.ALL -> true
                RecordingFilter.INCOMING -> rec.callDirection == CallDirection.INCOMING
                RecordingFilter.OUTGOING -> rec.callDirection == CallDirection.OUTGOING
                RecordingFilter.MEMO -> rec.callDirection == CallDirection.MEMO
                RecordingFilter.STARRED -> rec.isStarred
            }
            val matchQuery = if (trimmed.isEmpty()) true else {
                rec.title.lowercase().contains(trimmed) ||
                    rec.contactName.lowercase().contains(trimmed) ||
                    rec.phoneNumber.lowercase().contains(trimmed) ||
                    rec.note.lowercase().contains(trimmed) ||
                    rec.fileName.lowercase().contains(trimmed)
            }
            matchFilter && matchQuery
        }.let { list ->
            when (sort) {
                RecordingSort.NEWEST -> list.sortedByDescending { it.timestampMillis }
                RecordingSort.OLDEST -> list.sortedBy { it.timestampMillis }
                RecordingSort.LONGEST -> list.sortedByDescending { it.durationMillis }
                RecordingSort.LARGEST -> list.sortedByDescending { it.fileSizeBytes }
            }
        }
        HomeUiState(
            allCount = recordings.size,
            totalSizeBytes = recordings.sumOf { it.fileSizeBytes },
            filteredRecordings = filtered,
            searchQuery = query,
            selectedFilter = filter,
            selectedSort = sort,
            isSyncing = syncing
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    init {
        viewModelScope.launch {
            CallRecorderService.events.collect { event ->
                when (event) {
                    is RecorderEvent.Saved -> {
                        _uiMessages.tryEmit("فایل ضبط‌شده در پوشه ذخیره شد")
                    }
                    is RecorderEvent.SkippedShort -> {
                        _uiMessages.tryEmit("ضبط کوتاه‌تر از ${event.seconds} ثانیه بود و ذخیره نشد")
                    }
                    is RecorderEvent.Error -> {
                        _uiMessages.tryEmit(event.message)
                    }
                }
            }
        }
    }

    fun refreshDeviceHealth() {
        _deviceHealth.value = XiaomiHelper.checkHealth(app)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSelectFilter(filter: RecordingFilter) {
        _selectedFilter.value = filter
    }

    fun onSelectSort(sort: RecordingSort) {
        _selectedSort.value = sort
    }

    fun toggleAutoRecord(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setAutoRecordEnabled(enabled)
            _uiMessages.tryEmit(
                if (enabled) "ضبط خودکار تماس‌ها فعال شد"
                else "ضبط خودکار خاموش شد (حالت دستی)"
            )
        }
    }

    fun setAutoRecordRule(rule: AutoRecordRule) {
        viewModelScope.launch { settingsRepo.setAutoRecordRule(rule) }
    }

    fun setFormatPreset(preset: AudioFormatPreset) {
        viewModelScope.launch {
            settingsRepo.setFormatPreset(preset)
            _uiMessages.tryEmit("کیفیت ضبط روی «${preset.titleFa}» تنظیم شد")
        }
    }

    fun setAudioSource(source: AudioSourceOption) {
        viewModelScope.launch { settingsRepo.setAudioSource(source) }
    }

    fun setStartDelaySeconds(seconds: Int) {
        viewModelScope.launch { settingsRepo.setStartDelaySeconds(seconds) }
    }

    fun setMinDurationSeconds(seconds: Int) {
        viewModelScope.launch { settingsRepo.setMinDurationSeconds(seconds) }
    }

    fun setAutoSpeakerphoneHint(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setAutoSpeakerphoneHint(enabled)
            _uiMessages.tryEmit(
                if (enabled) "بلندگوی خودکار برای ضبط شفاف دوطرفه فعال شد"
                else "بلندگوی خودکار خاموش شد"
            )
        }
    }

    fun setShowPostCallNotification(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setShowPostCallNotification(enabled) }
    }

    fun setAutoDeletePolicy(policy: AutoDeletePolicy) {
        viewModelScope.launch {
            settingsRepo.setAutoDeletePolicy(policy)
            val removed = recordingRepo.applyAutoDelete(policy)
            if (removed > 0) {
                _uiMessages.tryEmit("$removed فایل قدیمی پاکسازی شد")
            }
        }
    }

    fun setFolderName(name: String) {
        viewModelScope.launch {
            settingsRepo.setFolderName(name)
            storageManager.ensureDefaultFolderExists(name)
            _uiMessages.tryEmit("پوشه ذخیره روی Recordings/$name تنظیم شد")
        }
    }

    fun onCustomFolderPicked(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                app.contentResolver.takePersistableUriPermission(uri, flags)
            }
            val display = extractFolderDisplayName(uri)
            settingsRepo.setCustomFolder(uri.toString(), display)
            _uiMessages.tryEmit("پوشه سفارشی «$display» انتخاب شد")
        }
    }

    fun resetToDefaultFolder() {
        viewModelScope.launch {
            settingsRepo.clearCustomFolder()
            val s = settingsRepo.getCurrentSettings()
            storageManager.ensureDefaultFolderExists(s.folderName)
            _uiMessages.tryEmit("مسیر به پوشه پیش‌فرض Recordings/${s.folderName} برگشت")
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDarkThemeEnabled(enabled) }
    }

    fun setUsePersianDigits(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setUsePersianDigits(enabled) }
    }

    fun setIncludeContactInFileName(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setIncludeContactInFileName(enabled) }
    }

    fun enablePinLock(pin: String) {
        viewModelScope.launch {
            settingsRepo.setAppLock(enabled = true, pinHash = AppLockHasher.hashPin(pin))
            _isPinUnlocked.value = true
            _uiMessages.tryEmit("قفل رمز عبور برنامه فعال شد")
        }
    }

    fun disablePinLock() {
        viewModelScope.launch {
            settingsRepo.setAppLock(enabled = false, pinHash = null)
            _isPinUnlocked.value = true
            _uiMessages.tryEmit("قفل رمز عبور غیرفعال شد")
        }
    }

    fun unlockWithPin(pin: String): Boolean {
        val ok = AppLockHasher.verifyPin(pin, settings.value.appLockPinHash)
        if (ok) _isPinUnlocked.value = true
        return ok
    }

    fun syncFolder() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val s = settingsRepo.getCurrentSettings()
                val added = recordingRepo.syncFolder(s.folderName)
                if (added > 0) {
                    _uiMessages.tryEmit("$added فایل جدید از پوشه اضافه شد")
                } else {
                    _uiMessages.tryEmit("لیست فایل‌ها با پوشه به‌روز است")
                }
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun startManualRecording() {
        refreshDeviceHealth()
        if (!_deviceHealth.value.hasMicPermission) {
            _uiMessages.tryEmit("لطفاً ابتدا اجازه دسترسی به میکروفون را بدهید")
            return
        }
        CallRecorderService.startManualRecording(app)
    }

    fun stopActiveRecording() {
        CallRecorderService.stopRecording(app)
    }

    fun cancelActiveRecording() {
        CallRecorderService.cancelRecording(app)
        _uiMessages.tryEmit("ضبط لغو شد")
    }

    fun togglePlay(recording: CallRecording) {
        playbackManager.togglePlayPause(recording)
    }

    fun openPlayerSheet(recording: CallRecording) {
        _expandedPlayerRecording.value = recording
        if (playbackState.value.activeRecording?.id != recording.id) {
            playbackManager.startPlayback(recording)
        }
    }

    fun openRecordingById(id: Long) {
        viewModelScope.launch {
            val rec = recordingRepo.getById(id) ?: return@launch
            openPlayerSheet(rec)
        }
    }

    fun closePlayerSheet() {
        _expandedPlayerRecording.value = null
    }

    fun toggleStar(recording: CallRecording) {
        viewModelScope.launch {
            val newVal = !recording.isStarred
            recordingRepo.setStarred(recording.id, newVal)
            if (_expandedPlayerRecording.value?.id == recording.id) {
                _expandedPlayerRecording.value = recording.copy(isStarred = newVal)
            }
        }
    }

    fun renameRecording(recording: CallRecording, newTitle: String) {
        viewModelScope.launch {
            recordingRepo.rename(recording, newTitle)
            if (_expandedPlayerRecording.value?.id == recording.id) {
                _expandedPlayerRecording.value = recording.copy(title = newTitle.trim())
            }
            _uiMessages.tryEmit("نام فایل ویرایش شد")
        }
    }

    fun updateNote(recording: CallRecording, note: String) {
        viewModelScope.launch {
            recordingRepo.updateNote(recording.id, note)
            if (_expandedPlayerRecording.value?.id == recording.id) {
                _expandedPlayerRecording.value = recording.copy(note = note.trim())
            }
            _uiMessages.tryEmit("یادداشت ذخیره شد")
        }
    }

    fun deleteRecording(recording: CallRecording) {
        viewModelScope.launch {
            if (playbackState.value.activeRecording?.id == recording.id) {
                playbackManager.stop()
            }
            if (_expandedPlayerRecording.value?.id == recording.id) {
                _expandedPlayerRecording.value = null
            }
            recordingRepo.delete(recording)
            _uiMessages.tryEmit("فایل از برنامه و پوشه حذف شد")
        }
    }

    fun shareRecording(recording: CallRecording) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = recording.mimeType
            putExtra(Intent.EXTRA_STREAM, Uri.parse(recording.contentUri))
            putExtra(Intent.EXTRA_SUBJECT, recording.displayName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "اشتراک‌گذاری ضبط تماس").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { app.startActivity(chooser) }
            .onFailure { _uiMessages.tryEmit("امکان اشتراک‌گذاری این فایل وجود ندارد") }
    }

    fun openFolderInFileManager() {
        val s = settings.value
        storageManager.ensureDefaultFolderExists(s.folderName)
        XiaomiHelper.openRecordingsFolder(app, s.folderName, s.customFolderTreeUri)
    }

    private fun extractFolderDisplayName(uri: Uri): String {
        return runCatching {
            val docId = DocumentsContract.getTreeDocumentId(uri)
            val path = docId.substringAfter(':', docId)
            "حافظه داخلی / $path"
        }.getOrDefault("پوشه سفارشی")
    }
}
