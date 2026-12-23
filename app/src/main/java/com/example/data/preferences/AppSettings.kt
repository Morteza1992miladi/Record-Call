package com.example.data.preferences

import com.example.data.model.AudioFormatPreset
import com.example.data.model.AudioSourceOption
import com.example.data.model.AutoDeletePolicy
import com.example.data.model.AutoRecordRule

data class AppSettings(
    // Auto-record is ON by default as requested
    val autoRecordEnabled: Boolean = true,
    val autoRecordRule: AutoRecordRule = AutoRecordRule.ALL_CALLS,
    val formatPreset: AudioFormatPreset = AudioFormatPreset.BALANCED_AAC,
    val audioSource: AudioSourceOption = AudioSourceOption.VOICE_RECOGNITION,
    val startDelaySeconds: Int = 1,
    val minDurationSeconds: Int = 3,
    val autoSpeakerphoneHint: Boolean = false,
    val showPostCallNotification: Boolean = true,
    val showPersistentServiceNotification: Boolean = true,
    val autoDeletePolicy: AutoDeletePolicy = AutoDeletePolicy.NEVER,
    val folderName: String = "RecordCall",
    val customFolderTreeUri: String? = null,
    val customFolderDisplayName: String? = null,
    val darkThemeEnabled: Boolean = true,
    val usePersianDigits: Boolean = true,
    val includeContactInFileName: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPinHash: String? = null,
    val onboardingCompleted: Boolean = false
) {
    val activeFolderDisplayPath: String
        get() = customFolderDisplayName?.takeIf { it.isNotBlank() }
            ?: "حافظه داخلی / Recordings / $folderName"
}
