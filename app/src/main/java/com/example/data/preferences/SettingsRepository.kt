package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AudioFormatPreset
import com.example.data.model.AudioSourceOption
import com.example.data.model.AutoDeletePolicy
import com.example.data.model.AutoRecordRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.recordCallDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "record_call_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val AUTO_RECORD_ENABLED = booleanPreferencesKey("auto_record_enabled")
        val AUTO_RECORD_RULE = stringPreferencesKey("auto_record_rule")
        val FORMAT_PRESET = stringPreferencesKey("format_preset")
        val AUDIO_SOURCE = stringPreferencesKey("audio_source")
        val START_DELAY_SECONDS = intPreferencesKey("start_delay_seconds")
        val MIN_DURATION_SECONDS = intPreferencesKey("min_duration_seconds")
        val AUTO_SPEAKERPHONE_HINT = booleanPreferencesKey("auto_speakerphone_hint")
        val POST_CALL_NOTIFICATION = booleanPreferencesKey("post_call_notification")
        val PERSISTENT_NOTIFICATION = booleanPreferencesKey("persistent_notification")
        val AUTO_DELETE_POLICY = stringPreferencesKey("auto_delete_policy")
        val FOLDER_NAME = stringPreferencesKey("folder_name")
        val CUSTOM_FOLDER_URI = stringPreferencesKey("custom_folder_uri")
        val CUSTOM_FOLDER_NAME = stringPreferencesKey("custom_folder_name")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val PERSIAN_DIGITS = booleanPreferencesKey("persian_digits")
        val INCLUDE_CONTACT_IN_FILENAME = booleanPreferencesKey("include_contact_in_filename")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val settingsFlow: Flow<AppSettings> = context.recordCallDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs ->
            AppSettings(
                autoRecordEnabled = prefs[Keys.AUTO_RECORD_ENABLED] ?: true,
                autoRecordRule = AutoRecordRule.fromId(prefs[Keys.AUTO_RECORD_RULE] ?: AutoRecordRule.ALL_CALLS.id),
                formatPreset = AudioFormatPreset.fromId(prefs[Keys.FORMAT_PRESET] ?: AudioFormatPreset.BALANCED_AAC.id),
                audioSource = AudioSourceOption.fromId(prefs[Keys.AUDIO_SOURCE] ?: AudioSourceOption.VOICE_RECOGNITION.id),
                startDelaySeconds = prefs[Keys.START_DELAY_SECONDS] ?: 1,
                minDurationSeconds = prefs[Keys.MIN_DURATION_SECONDS] ?: 3,
                autoSpeakerphoneHint = prefs[Keys.AUTO_SPEAKERPHONE_HINT] ?: false,
                showPostCallNotification = prefs[Keys.POST_CALL_NOTIFICATION] ?: true,
                showPersistentServiceNotification = prefs[Keys.PERSISTENT_NOTIFICATION] ?: true,
                autoDeletePolicy = AutoDeletePolicy.fromId(prefs[Keys.AUTO_DELETE_POLICY] ?: AutoDeletePolicy.NEVER.id),
                folderName = sanitizeFolderName(prefs[Keys.FOLDER_NAME] ?: "RecordCall"),
                customFolderTreeUri = prefs[Keys.CUSTOM_FOLDER_URI],
                customFolderDisplayName = prefs[Keys.CUSTOM_FOLDER_NAME],
                darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
                usePersianDigits = prefs[Keys.PERSIAN_DIGITS] ?: true,
                includeContactInFileName = prefs[Keys.INCLUDE_CONTACT_IN_FILENAME] ?: true,
                appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
                appLockPinHash = prefs[Keys.APP_LOCK_PIN_HASH],
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
            )
        }

    suspend fun getCurrentSettings(): AppSettings = settingsFlow.first()

    suspend fun setAutoRecordEnabled(enabled: Boolean) {
        context.recordCallDataStore.edit { it[Keys.AUTO_RECORD_ENABLED] = enabled }
    }

    suspend fun setAutoRecordRule(rule: AutoRecordRule) {
        context.recordCallDataStore.edit { it[Keys.AUTO_RECORD_RULE] = rule.id }
    }

    suspend fun setFormatPreset(preset: AudioFormatPreset) {
        context.recordCallDataStore.edit { it[Keys.FORMAT_PRESET] = preset.id }
    }

    suspend fun setAudioSource(source: AudioSourceOption) {
        context.recordCallDataStore.edit { it[Keys.AUDIO_SOURCE] = source.id }
    }

    suspend fun setStartDelaySeconds(seconds: Int) {
        context.recordCallDataStore.edit { it[Keys.START_DELAY_SECONDS] = seconds.coerceIn(0, 10) }
    }

    suspend fun setMinDurationSeconds(seconds: Int) {
        context.recordCallDataStore.edit { it[Keys.MIN_DURATION_SECONDS] = seconds.coerceIn(0, 60) }
    }

    suspend fun setAutoSpeakerphoneHint(enabled: Boolean) {
        context.recordCallDataStore.edit { it[Keys.AUTO_SPEAKERPHONE_HINT] = enabled }
    }

    suspend fun setShowPostCallNotification(enabled: Boolean) {
        context.recordCallDataStore.edit { it[Keys.POST_CALL_NOTIFICATION] = enabled }
    }

    suspend fun setShowPersistentServiceNotification(enabled: Boolean) {
        context.recordCallDataStore.edit { it[Keys.PERSISTENT_NOTIFICATION] = enabled }
    }

    suspend fun setAutoDeletePolicy(policy: AutoDeletePolicy) {
        context.recordCallDataStore.edit { it[Keys.AUTO_DELETE_POLICY] = policy.id }
    }

    suspend fun setFolderName(name: String) {
        context.recordCallDataStore.edit {
            it[Keys.FOLDER_NAME] = sanitizeFolderName(name)
            it.remove(Keys.CUSTOM_FOLDER_URI)
            it.remove(Keys.CUSTOM_FOLDER_NAME)
        }
    }

    suspend fun setCustomFolder(treeUri: String, displayName: String) {
        context.recordCallDataStore.edit {
            it[Keys.CUSTOM_FOLDER_URI] = treeUri
            it[Keys.CUSTOM_FOLDER_NAME] = displayName
        }
    }

    suspend fun clearCustomFolder() {
        context.recordCallDataStore.edit {
            it.remove(Keys.CUSTOM_FOLDER_URI)
            it.remove(Keys.CUSTOM_FOLDER_NAME)
        }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.recordCallDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setUsePersianDigits(enabled: Boolean) {
        context.recordCallDataStore.edit { it[Keys.PERSIAN_DIGITS] = enabled }
    }

    suspend fun setIncludeContactInFileName(enabled: Boolean) {
        context.recordCallDataStore.edit { it[Keys.INCLUDE_CONTACT_IN_FILENAME] = enabled }
    }

    suspend fun setAppLock(enabled: Boolean, pinHash: String?) {
        context.recordCallDataStore.edit {
            it[Keys.APP_LOCK_ENABLED] = enabled
            if (pinHash != null) it[Keys.APP_LOCK_PIN_HASH] = pinHash else it.remove(Keys.APP_LOCK_PIN_HASH)
        }
    }

    suspend fun setOnboardingCompleted() {
        context.recordCallDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = true }
    }

    private fun sanitizeFolderName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\- ]"), "")
        return cleaned.ifBlank { "RecordCall" }
    }
}
