package com.example

import com.example.data.model.AudioFormatPreset
import com.example.data.model.AutoRecordRule
import com.example.data.model.CallDirection
import com.example.data.preferences.AppSettings
import com.example.util.AppLockHasher
import com.example.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordCallUnitTests {

    @Test
    fun jalaliConversion_nowruz1405_isAccurate() {
        // 2026-03-21 is 1 Farvardin 1405
        val (jy, jm, jd) = Formatters.gregorianToJalali(2026, 3, 21)
        assertEquals(1405, jy)
        assertEquals(1, jm)
        assertEquals(1, jd)
    }

    @Test
    fun formatDuration_formatsMinutesAndHours() {
        assertEquals("00:45", Formatters.formatDuration(45_000L, usePersian = false))
        assertEquals("۰۱:۰۵", Formatters.formatDuration(65_000L, usePersian = true))
        assertEquals("1:02:03", Formatters.formatDuration(3_723_000L, usePersian = false))
    }

    @Test
    fun formatFileSize_formatsBytesKbAndMb() {
        assertEquals("512 بایت", Formatters.formatFileSize(512L, usePersian = false))
        assertEquals("100 کیلوبایت", Formatters.formatFileSize(102_400L, usePersian = false))
        assertTrue(Formatters.formatFileSize(2_097_152L, usePersian = true).contains("مگابایت"))
    }

    @Test
    fun appLockHasher_verifiesMatchingPinAndRejectsWrongPin() {
        val hash = AppLockHasher.hashPin("1371")
        assertNotEquals("1371", hash)
        assertTrue(AppLockHasher.verifyPin("1371", hash))
        assertFalse(AppLockHasher.verifyPin("9999", hash))
    }

    @Test
    fun defaultSettings_autoRecordEnabledAndBalancedPreset() {
        val defaults = AppSettings()
        assertTrue(defaults.autoRecordEnabled)
        assertEquals(AutoRecordRule.ALL_CALLS, defaults.autoRecordRule)
        assertEquals(AudioFormatPreset.BALANCED_AAC, defaults.formatPreset)
        assertEquals("RecordCall", defaults.folderName)
    }

    @Test
    fun callDirection_mapsCodesSafely() {
        assertEquals(CallDirection.INCOMING, CallDirection.fromCode("IN"))
        assertEquals(CallDirection.OUTGOING, CallDirection.fromCode("out"))
        assertEquals(CallDirection.MEMO, CallDirection.fromCode("UNKNOWN"))
    }
}
