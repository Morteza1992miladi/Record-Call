package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CallDirection(val code: String, val labelFa: String) {
    INCOMING("IN", "ورودی"),
    OUTGOING("OUT", "خروجی"),
    MEMO("MEMO", "یادداشت صوتی");

    companion object {
        fun fromCode(code: String): CallDirection =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MEMO
    }
}

@Entity(tableName = "call_recordings")
data class CallRecording(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val phoneNumber: String = "",
    val contactName: String = "",
    val direction: String = CallDirection.MEMO.code,
    val timestampMillis: Long = System.currentTimeMillis(),
    val durationMillis: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val fileName: String,
    val contentUri: String,
    val folderPath: String,
    val mimeType: String = "audio/mp4",
    val formatLabel: String = "M4A · AAC",
    val bitrateKbps: Int = 64,
    val sampleRateHz: Int = 44100,
    val audioSourceLabel: String = "تشخیص صدا",
    val isStarred: Boolean = false,
    val note: String = ""
) {
    val callDirection: CallDirection
        get() = CallDirection.fromCode(direction)

    val displayName: String
        get() = when {
            contactName.isNotBlank() -> contactName
            phoneNumber.isNotBlank() -> phoneNumber
            title.isNotBlank() -> title
            else -> fileName
        }
}

enum class AudioFormatPreset(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val extension: String,
    val mimeType: String,
    val bitrateKbps: Int,
    val sampleRateHz: Int,
    val approxSizePerMinLabel: String,
    val badgeLabel: String
) {
    ULTRA_COMPACT_AMR(
        id = "amr_wb",
        titleFa = "حجم فوق‌العاده کم (AMR-WB)",
        subtitleFa = "مناسب تماس‌های طولانی، صدای شفاف مکالمه",
        extension = "3gp",
        mimeType = "audio/3gpp",
        bitrateKbps = 24,
        sampleRateHz = 16000,
        approxSizePerMinLabel = "≈ ۰.۱۲ مگابایت/دقیقه",
        badgeLabel = "3GP · AMR"
    ),
    COMPACT_AAC(
        id = "aac_compact",
        titleFa = "بهینه و اقتصادی (AAC 32k)",
        subtitleFa = "کیفیت مکالمه عالی با حجم بسیار کم",
        extension = "m4a",
        mimeType = "audio/mp4",
        bitrateKbps = 32,
        sampleRateHz = 24000,
        approxSizePerMinLabel = "≈ ۰.۲۴ مگابایت/دقیقه",
        badgeLabel = "M4A · 32k"
    ),
    BALANCED_AAC(
        id = "aac_balanced",
        titleFa = "تعادل حرفه‌ای (پیشنهادی)",
        subtitleFa = "کیفیت بسیار بالا + حجم عالی (AAC-LC 64k)",
        extension = "m4a",
        mimeType = "audio/mp4",
        bitrateKbps = 64,
        sampleRateHz = 44100,
        approxSizePerMinLabel = "≈ ۰.۴۸ مگابایت/دقیقه",
        badgeLabel = "M4A · 64k"
    ),
    HIGH_QUALITY_AAC(
        id = "aac_hd",
        titleFa = "کیفیت استودیویی HD",
        subtitleFa = "بالاترین وضوح صدا برای ضبط مهم (128k)",
        extension = "m4a",
        mimeType = "audio/mp4",
        bitrateKbps = 128,
        sampleRateHz = 48000,
        approxSizePerMinLabel = "≈ ۰.۹۵ مگابایت/دقیقه",
        badgeLabel = "M4A · HD"
    );

    companion object {
        fun fromId(id: String): AudioFormatPreset =
            entries.firstOrNull { it.id == id } ?: BALANCED_AAC
    }
}

enum class AudioSourceOption(
    val id: String,
    val titleFa: String,
    val subtitleFa: String
) {
    VOICE_RECOGNITION(
        id = "voice_recognition",
        titleFa = "تشخیص صدا (پیشنهادی شیائومی)",
        subtitleFa = "کمترین نویز و بهترین کیفیت روی 11T Pro"
    ),
    CAMCORDER(
        id = "camcorder",
        titleFa = "میکروفون دوگانه (ضبط بلندگو)",
        subtitleFa = "ضبط بسیار شفاف هر دو طرف روی اسپیکر بدون حذف صدا"
    ),
    VOICE_CALL(
        id = "voice_call",
        titleFa = "خط تماس دوطرفه (Voice Call)",
        subtitleFa = "با بازگشت خودکار به میکروفون در صورت محدودیت اندروید"
    ),
    VOICE_COMMUNICATION(
        id = "voice_communication",
        titleFa = "ارتباط صوتی (حذف اکو)",
        subtitleFa = "مناسب تماس روی اسپیکر یا هندزفری"
    ),
    MIC(
        id = "mic",
        titleFa = "میکروفون استاندارد",
        subtitleFa = "سازگاری کامل با تمام دستگاه‌ها"
    );

    companion object {
        fun fromId(id: String): AudioSourceOption =
            entries.firstOrNull { it.id == id } ?: VOICE_RECOGNITION
    }
}

enum class AutoRecordRule(
    val id: String,
    val titleFa: String,
    val subtitleFa: String
) {
    ALL_CALLS("all", "همه تماس‌ها", "ورودی و خروجی به‌صورت خودکار ضبط شوند"),
    UNKNOWN_ONLY("unknown", "فقط شماره‌های ناشناس", "شماره‌هایی که در مخاطبین ذخیره نیستند"),
    INCOMING_ONLY("incoming", "فقط تماس‌های ورودی", "تماس‌هایی که با شما گرفته می‌شود"),
    OUTGOING_ONLY("outgoing", "فقط تماس‌های خروجی", "تماس‌هایی که شما برقرار می‌کنید");

    companion object {
        fun fromId(id: String): AutoRecordRule =
            entries.firstOrNull { it.id == id } ?: ALL_CALLS
    }
}

enum class AutoDeletePolicy(
    val id: String,
    val days: Int,
    val titleFa: String
) {
    NEVER("never", 0, "هرگز (نگهداری همیشگی)"),
    DAYS_30("30d", 30, "بعد از ۳۰ روز"),
    DAYS_60("60d", 60, "بعد از ۶۰ روز"),
    DAYS_90("90d", 90, "بعد از ۹۰ روز");

    companion object {
        fun fromId(id: String): AutoDeletePolicy =
            entries.firstOrNull { it.id == id } ?: NEVER
    }
}

enum class RecordingFilter(val labelFa: String) {
    ALL("همه"),
    INCOMING("ورودی"),
    OUTGOING("خروجی"),
    MEMO("یادداشت‌ها"),
    STARRED("مهم")
}

enum class RecordingSort(val labelFa: String) {
    NEWEST("جدیدترین"),
    OLDEST("قدیمی‌ترین"),
    LONGEST("طولانی‌ترین"),
    LARGEST("حجیم‌ترین")
}
