package com.example.data.model

import java.time.LocalDate

enum class IndonesiaTimeZone(val label: String, val offsetHours: Double, val zoneId: String) {
    WIB("WIB", 7.0, "Asia/Jakarta"),
    WITA("WITA", 8.0, "Asia/Makassar"),
    WIT("WIT", 9.0, "Asia/Jayapura");

    companion object {
        fun fromLongitude(lon: Double): IndonesiaTimeZone = when {
            lon < 115.0 -> WIB
            lon < 130.0 -> WITA
            else -> WIT
        }
    }
}

data class CityLocation(
    val id: String,
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val timeZone: IndonesiaTimeZone,
    val isGps: Boolean = false,
    val district: String = "",
    val fullAddress: String = "",
    val accuracyMeters: Float? = null,
    val altitudeMeters: Double? = null,
    val providerLabel: String = "",
) {
    fun formattedCoords(): String {
        val latDir = if (latitude >= 0) "LU" else "LS"
        val lonDir = if (longitude >= 0) "BT" else "BB"
        return "${"%.4f".format(kotlin.math.abs(latitude))}° $latDir, ${"%.4f".format(kotlin.math.abs(longitude))}° $lonDir"
    }
}

enum class PrayerKey(
    val displayName: String,
    val arabicName: String,
    val isObligatory: Boolean,
    val defaultEnabled: Boolean,
    val notificationId: Int,
) {
    IMSAK("Imsak", "الإمساك", false, true, 1001),
    SUBUH("Subuh", "الفجر", true, true, 1002),
    TERBIT("Terbit", "الشروق", false, false, 1003),
    DHUHA("Dhuha", "الضحى", false, false, 1004),
    DZUHUR("Dzuhur", "الظهر", true, true, 1005),
    ASHAR("Ashar", "العصر", true, true, 1006),
    MAGHRIB("Maghrib", "المغرب", true, true, 1007),
    ISYA("Isya", "العشاء", true, true, 1008),
    TAHAJUD("Tahajud", "التهجد", false, false, 1009),
}

data class DailyPrayerSchedule(
    val date: LocalDate,
    val hijriDate: String,
    val city: CityLocation,
    val sourceLabel: String,
    val isFromNetwork: Boolean,
    val imsak: String,
    val subuh: String,
    val terbit: String,
    val dhuha: String,
    val dzuhur: String,
    val ashar: String,
    val maghrib: String,
    val isya: String,
    val tahajud: String,
) {
    fun timeFor(key: PrayerKey): String = when (key) {
        PrayerKey.IMSAK -> imsak
        PrayerKey.SUBUH -> subuh
        PrayerKey.TERBIT -> terbit
        PrayerKey.DHUHA -> dhuha
        PrayerKey.DZUHUR -> dzuhur
        PrayerKey.ASHAR -> ashar
        PrayerKey.MAGHRIB -> maghrib
        PrayerKey.ISYA -> isya
        PrayerKey.TAHAJUD -> tahajud
    }
}

data class NextPrayerInfo(
    val key: PrayerKey,
    val targetTime: String,
    val remainingMillis: Long,
    val isTomorrow: Boolean = false,
)

data class SunnahPrayerScheduleItem(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val timeWindow: String,
    val rakaat: String,
    val benefit: String,
    val isActiveNow: Boolean = false,
)

enum class AsrMazhab(val label: String, val shadowFactor: Int, val apiSchool: Int) {
    SYAFII("Syafi'i (Standar RI)", 1, 0),
    HANAFI("Hanafi", 2, 1),
}

enum class AdzanSoundType(val label: String, val sourceSubtitle: String) {
    ADZAN_MAKKAH("Adzan Makkah", "Masjidil Haram, Makkah (Archive.org)"),
    ADZAN_MADINAH("Adzan Madinah", "Masjid Nabawi, Madinah (Archive.org)"),
    ADZAN_ALAQSA("Adzan Al-Aqsa", "Masjid Al-Aqsa, Palestina (Archive.org)"),
    ADZAN_ABU_USAMAH("Adzan Abu Usamah", "Muezzin Ust. Abu Usamah (Archive.org)"),
    SYSTEM_DEFAULT("Nada Sistem", "Nada notifikasi bawaan perangkat");

    companion object {
        fun fromStoredName(name: String?): AdzanSoundType = when (name) {
            "ADZAN_MERDU", null -> ADZAN_MAKKAH
            else -> entries.find { it.name == name } ?: ADZAN_MAKKAH
        }
    }
}

enum class SubuhAdzanSoundType(val label: String, val sourceSubtitle: String) {
    SUBUH_MAKKAH("Adzan Subuh Makkah", "Fajr Masjidil Haram — Ash-Shalatu Khairum Minan Naum"),
    SUBUH_MERDU("Adzan Subuh Merdu", "Kumandang Adzan Subuh Khusus"),
    FOLLOW_MAIN("Sama dengan Adzan Harian", "Menggunakan suara Adzan utama");

    companion object {
        fun fromStoredName(name: String?): SubuhAdzanSoundType =
            entries.find { it.name == name } ?: SUBUH_MAKKAH
    }
}

enum class PreReminderSoundType(val label: String) {
    VOICE_REMINDER("Voice Over Pria (Alami)"),
    VOICE_REMINDER_FEMALE("Voice Over Wanita (Alami)"),
    SAKINAH_CHIME("Nada Dering Adzani"),
    DEVICE_RINGTONE("Nada Dering Ponsel"),
}

data class AdzanSettings(
    val enabledPrayers: Set<PrayerKey> = setOf(
        PrayerKey.IMSAK,
        PrayerKey.SUBUH,
        PrayerKey.DZUHUR,
        PrayerKey.ASHAR,
        PrayerKey.MAGHRIB,
        PrayerKey.ISYA,
    ),
    val preAdzanReminder: Boolean = true,
    val ihtiyatMinutes: Int = 2,
    val mazhab: AsrMazhab = AsrMazhab.SYAFII,
    val playSound: Boolean = true,
    val vibrate: Boolean = true,
    val adzanSound: AdzanSoundType = AdzanSoundType.ADZAN_MAKKAH,
    val adzanSubuhSound: SubuhAdzanSoundType = SubuhAdzanSoundType.SUBUH_MAKKAH,
    val preReminderSound: PreReminderSoundType = PreReminderSoundType.VOICE_REMINDER,
)

data class SurahSummary(
    val number: Int,
    val nameLatin: String,
    val nameArabic: String,
    val totalAyah: Int,
    val revelationPlace: String,
    val meaning: String,
    val description: String = "",
)

data class AyahItem(
    val numberInSurah: Int,
    val arabic: String,
    val latin: String,
    val translationId: String,
    val audioUrl: String = "",
)

data class SurahDetail(
    val summary: SurahSummary,
    val ayahs: List<AyahItem>,
    val fullAudioUrl: String = "",
    val isOfflineFallback: Boolean = false,
)

data class LastReadPosition(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
)

data class DuaItem(
    val id: String,
    val title: String,
    val category: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val note: String = "",
)

enum class GuideIllustration {
    NONE,
    WUDHU_HANDS,
    WUDHU_MOUTH_NOSE,
    WUDHU_FACE,
    WUDHU_ARMS,
    WUDHU_HEAD,
    WUDHU_EARS,
    WUDHU_FEET,
    WUDHU_DUA,
    SHOLAT_TAKBIR,
    SHOLAT_QIYAM,
    SHOLAT_RUKU,
    SHOLAT_ITIDAL,
    SHOLAT_SUJUD,
    SHOLAT_DUDUK,
    SHOLAT_TASYAHUD,
    SHOLAT_SALAM,
}

enum class QuranReaderMode(val label: String) {
    MUSHAF("Mushaf Asli"),
    AYAT("Terjemahan"),
}

data class GuideStep(
    val number: Int,
    val title: String,
    val description: String,
    val arabic: String = "",
    val latin: String = "",
    val translation: String = "",
    val illustration: GuideIllustration = GuideIllustration.NONE,
    val illustrationCaption: String = "",
)

data class SunnahGuideItem(
    val id: String,
    val name: String,
    val arabicName: String,
    val time: String,
    val rakaat: String,
    val hukum: String,
    val niatArabic: String,
    val niatLatin: String,
    val niatTranslation: String,
    val stepsSummary: String,
    val keutamaan: String,
)
