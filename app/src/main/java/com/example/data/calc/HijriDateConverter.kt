package com.example.data.calc

import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

data class HijriDateParts(
    val day: Int,
    val monthIndex: Int, // 0 = Muharram .. 11 = Dzulhijjah
    val monthName: String,
    val year: Int,
) {
    val formatted: String get() = "$day $monthName $year H"
}

data class IslamicMilestone(
    val title: String,
    val category: String,
    val description: String,
    val isMajorHoliday: Boolean,
    val isSunnahFast: Boolean = false,
)

object HijriDateConverter {
    private val JAKARTA_ZONE = ZoneId.of("Asia/Jakarta")
    private val ICU_JAKARTA_TZ = TimeZone.getTimeZone("Asia/Jakarta")

    val monthNamesId = listOf(
        "Muharram",
        "Safar",
        "Rabiul Awal",
        "Rabiul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Sya'ban",
        "Ramadhan",
        "Syawal",
        "Dzulqa'dah",
        "Dzulhijjah",
    )

    fun toHijriParts(date: LocalDate): HijriDateParts? {
        return try {
            val instant = date.atStartOfDay(JAKARTA_ZONE).toInstant()
            val islamic = IslamicCalendar(ICU_JAKARTA_TZ).apply {
                calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                time = Date.from(instant)
            }
            val day = islamic.get(IslamicCalendar.DAY_OF_MONTH)
            val monthIndex = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val year = islamic.get(IslamicCalendar.YEAR)
            HijriDateParts(
                day = day,
                monthIndex = monthIndex,
                monthName = monthNamesId[monthIndex],
                year = year,
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Converts a Hijri date (Umm al-Qura) back to Gregorian [LocalDate].
     * monthIndex: 0 = Muharram .. 11 = Dzulhijjah
     */
    fun toGregorian(hijriYear: Int, monthIndex: Int, day: Int): LocalDate? {
        return try {
            val safeMonth = monthIndex.coerceIn(0, 11)
            val safeDay = day.coerceIn(1, 30)
            val islamic = IslamicCalendar(ICU_JAKARTA_TZ).apply {
                calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                clear()
                set(IslamicCalendar.YEAR, hijriYear)
                set(IslamicCalendar.MONTH, safeMonth)
                set(IslamicCalendar.DAY_OF_MONTH, safeDay)
                set(IslamicCalendar.HOUR_OF_DAY, 12)
                set(IslamicCalendar.MINUTE, 0)
                set(IslamicCalendar.SECOND, 0)
            }
            val instant = Instant.ofEpochMilli(islamic.timeInMillis)
            instant.atZone(JAKARTA_ZONE).toLocalDate()
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Returns the Gregorian dates of a full Hijri month (29 or 30 days).
     */
    fun gregorianDatesForHijriMonth(hijriYear: Int, monthIndex: Int): List<Pair<HijriDateParts, LocalDate>> {
        val start = toGregorian(hijriYear, monthIndex, 1) ?: return emptyList()
        return buildList {
            for (offset in 0L..30L) {
                val gDate = start.plusDays(offset)
                val h = toHijriParts(gDate) ?: continue
                if (h.year == hijriYear && h.monthIndex == monthIndex) {
                    add(h to gDate)
                } else if (isNotEmpty()) {
                    break
                }
            }
        }
    }

    /**
     * Finds the Hijri year and start Gregorian date of the active or upcoming 1 Ramadhan.
     */
    fun currentOrNextRamadan(fromDate: LocalDate = LocalDate.now()): Pair<Int, LocalDate>? {
        val todayHijri = toHijriParts(fromDate) ?: return null
        val targetHijriYear = if (todayHijri.monthIndex <= 8) todayHijri.year else todayHijri.year + 1
        val start = toGregorian(targetHijriYear, 8, 1) ?: return null
        return targetHijriYear to start
    }

    fun isInRamadan(date: LocalDate = LocalDate.now()): Boolean =
        toHijriParts(date)?.monthIndex == 8

    fun formatHijri(date: LocalDate): String = toHijriParts(date)?.formatted ?: ""

    fun milestoneFor(h: HijriDateParts): IslamicMilestone? {
        return when (h.monthIndex to h.day) {
            0 to 1 -> IslamicMilestone(
                title = "Tahun Baru Islam (1 Muharram)",
                category = "Hari Besar",
                description = "Awal tahun Hijriah — momen hijrah spiritual dan muhasabah diri.",
                isMajorHoliday = true,
            )
            0 to 9 -> IslamicMilestone(
                title = "Puasa Sunnah Tasu'a (9 Muharram)",
                category = "Puasa Sunnah",
                description = "Disunnahkan mengiringi puasa Asyura pada 10 Muharram.",
                isMajorHoliday = false,
                isSunnahFast = true,
            )
            0 to 10 -> IslamicMilestone(
                title = "Puasa Sunnah Asyura (10 Muharram)",
                category = "Puasa Sunnah",
                description = "Menghapus dosa setahun yang lalu (HR. Muslim).",
                isMajorHoliday = false,
                isSunnahFast = true,
            )
            2 to 12 -> IslamicMilestone(
                title = "Maulid Nabi Muhammad SAW",
                category = "Hari Besar",
                description = "Peringatan kelahiran Rasulullah SAW — memperbanyak shalawat & meneladani akhlak beliau.",
                isMajorHoliday = true,
            )
            6 to 27 -> IslamicMilestone(
                title = "Isra Mi'raj Nabi Muhammad SAW",
                category = "Hari Besar",
                description = "Peristiwa agung perjalanan malam dan perintah sholat lima waktu.",
                isMajorHoliday = true,
            )
            7 to 15 -> IslamicMilestone(
                title = "Nisfu Sya'ban (15 Sya'ban)",
                category = "Keutamaan",
                description = "Pertengahan bulan Sya'ban, momentum mempersiapkan diri menyambut Ramadhan.",
                isMajorHoliday = false,
            )
            8 to 1 -> IslamicMilestone(
                title = "Awal Ramadhan (1 Ramadhan)",
                category = "Ramadhan",
                description = "Memulai ibadah puasa wajib sebulan penuh dan sholat Tarawih.",
                isMajorHoliday = true,
            )
            8 to 17 -> IslamicMilestone(
                title = "Nuzulul Qur'an (17 Ramadhan)",
                category = "Hari Besar",
                description = "Peringatan turunnya wahyu pertama Al-Quran kepada Nabi Muhammad SAW.",
                isMajorHoliday = true,
            )
            8 to 21, 8 to 23, 8 to 25, 8 to 27, 8 to 29 -> IslamicMilestone(
                title = "Malam Ganjil Lailatul Qadar",
                category = "Ramadhan",
                description = "10 malam terakhir Ramadhan — perbanyak i'tikaf, qiyamul lail & doa.",
                isMajorHoliday = false,
            )
            9 to 1 -> IslamicMilestone(
                title = "Hari Raya Idulfitri (1 Syawal)",
                category = "Hari Raya",
                description = "Hari kemenangan setelah berpuasa Ramadhan. Diharamkan berpuasa.",
                isMajorHoliday = true,
            )
            11 to 8 -> IslamicMilestone(
                title = "Puasa Sunnah Tarwiyah (8 Dzulhijjah)",
                category = "Puasa Sunnah",
                description = "Termasuk 10 hari terbaik di bulan Dzulhijjah untuk beramal shalih.",
                isMajorHoliday = false,
                isSunnahFast = true,
            )
            11 to 9 -> IslamicMilestone(
                title = "Puasa Sunnah Arafah (9 Dzulhijjah)",
                category = "Puasa Sunnah",
                description = "Menghapus dosa setahun lalu dan setahun yang akan datang (HR. Muslim).",
                isMajorHoliday = false,
                isSunnahFast = true,
            )
            11 to 10 -> IslamicMilestone(
                title = "Hari Raya Iduladha (10 Dzulhijjah)",
                category = "Hari Raya",
                description = "Hari Raya Kurban — sholat Id dan penyembelihan hewan kurban. Diharamkan berpuasa.",
                isMajorHoliday = true,
            )
            else -> null
        }
    }

    fun isForbiddenToFast(h: HijriDateParts): Boolean =
        (h.monthIndex == 9 && h.day == 1) || (h.monthIndex == 11 && h.day in 10..13)

    fun isSunnahFastDay(date: LocalDate, h: HijriDateParts?): Boolean {
        if (h == null || h.monthIndex == 8 || isForbiddenToFast(h)) return false
        return date.dayOfWeek == DayOfWeek.MONDAY ||
            date.dayOfWeek == DayOfWeek.THURSDAY ||
            h.day in 13..15 ||
            milestoneFor(h)?.isSunnahFast == true
    }
}
