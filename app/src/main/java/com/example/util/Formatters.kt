package com.example.util

import java.util.Calendar
import java.util.Locale

object Formatters {

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val jalaliMonths = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    fun toDigits(input: String, usePersian: Boolean): String {
        if (!usePersian) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDuration(durationMillis: Long, usePersian: Boolean = true): String {
        val totalSeconds = (durationMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val raw = if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
        return toDigits(raw, usePersian)
    }

    fun formatFileSize(bytes: Long, usePersian: Boolean = true): String {
        val raw = when {
            bytes < 1024L -> "$bytes بایت"
            bytes < 1024L * 1024L -> String.format(Locale.US, "%.0f کیلوبایت", bytes / 1024.0)
            bytes < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f مگابایت", bytes / (1024.0 * 1024.0))
            else -> String.format(Locale.US, "%.2f گیگابایت", bytes / (1024.0 * 1024.0 * 1024.0))
        }
        return toDigits(raw, usePersian)
    }

    fun formatJalaliDateTime(timestampMillis: Long, usePersian: Boolean = true): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val (_, jm, jd) = gregorianToJalali(gy, gm, gd)
        val timePart = String.format(Locale.US, "%02d:%02d", hour, minute)

        val now = Calendar.getInstance()
        val isToday = now.get(Calendar.YEAR) == gy &&
            now.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
        now.add(Calendar.DAY_OF_YEAR, -1)
        val isYesterday = now.get(Calendar.YEAR) == gy &&
            now.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)

        val datePart = when {
            isToday -> "امروز"
            isYesterday -> "دیروز"
            else -> "$jd ${jalaliMonths[(jm - 1).coerceIn(0, 11)]}"
        }
        return toDigits("$datePart · $timePart", usePersian)
    }

    fun formatJalaliFullDate(timestampMillis: Long, usePersian: Boolean = true): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val (jy, jm, jd) = gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val timePart = String.format(
            Locale.US,
            "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
        return toDigits("$jd ${jalaliMonths[(jm - 1).coerceIn(0, 11)]} $jy · ساعت $timePart", usePersian)
    }

    /**
     * Exact Gregorian to Jalali (Solar Hijri / Shamsi) date conversion.
     */
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        var gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + days / 31
            jd = 1 + days % 31
        } else {
            jm = 7 + (days - 186) / 30
            jd = 1 + (days - 186) % 30
        }
        return Triple(jy, jm, jd)
    }
}
