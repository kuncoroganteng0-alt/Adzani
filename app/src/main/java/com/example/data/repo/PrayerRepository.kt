package com.example.data.repo

import com.example.data.calc.HijriDateConverter
import com.example.data.calc.PrayerTimeCalculator
import com.example.data.model.AdzanSettings
import com.example.data.model.CityLocation
import com.example.data.model.DailyPrayerSchedule
import com.example.data.remote.AlAdhanApi
import com.example.data.remote.NetworkModule
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PrayerRepository(
    private val api: AlAdhanApi = NetworkModule.alAdhanApi,
) {
    private val apiDateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    /**
     * Computes accurate offline Kemenag RI schedule immediately, then attempts to refine
     * via AlAdhan Kemenag RI endpoint (method=20). Gracefully keeps offline calculation if offline.
     */
    fun getOfflineDay(
        date: LocalDate,
        city: CityLocation,
        settings: AdzanSettings,
    ): DailyPrayerSchedule {
        return PrayerTimeCalculator.calculateDay(
            date = date,
            city = city,
            mazhab = settings.mazhab,
            ihtiyatMinutes = settings.ihtiyatMinutes,
        )
    }

    fun getOfflineMonth(
        year: Int,
        month: Int,
        city: CityLocation,
        settings: AdzanSettings,
    ): List<DailyPrayerSchedule> {
        return PrayerTimeCalculator.calculateMonth(
            year = year,
            month = month,
            city = city,
            mazhab = settings.mazhab,
            ihtiyatMinutes = settings.ihtiyatMinutes,
        )
    }

    suspend fun fetchOnlineDayOrFallback(
        date: LocalDate,
        city: CityLocation,
        settings: AdzanSettings,
    ): DailyPrayerSchedule {
        val offline = getOfflineDay(date, city, settings)
        return runCatching {
            val response = api.getTimings(
                dateDdMmYyyy = date.format(apiDateFormatter),
                latitude = city.latitude,
                longitude = city.longitude,
                method = 20, // Ministry of Religious Affairs, Indonesia (Kemenag RI)
                school = settings.mazhab.apiSchool,
                timeZone = city.timeZone.zoneId,
            )
            val timings = response.data?.timings ?: return offline
            val clean = { raw: String -> raw.trim().take(5) }
            val hijriStr = response.data.date?.hijri?.let { h ->
                val monthName = indonesianHijriMonth(h.month?.number) ?: h.month?.en.orEmpty()
                if (!h.day.isNullOrBlank() && !h.year.isNullOrBlank()) {
                    "${h.day} $monthName ${h.year} H"
                } else null
            } ?: HijriDateConverter.formatHijri(date)

            offline.copy(
                hijriDate = hijriStr,
                sourceLabel = "Kemenag RI (Online)",
                isFromNetwork = true,
                imsak = clean(timings.Imsak),
                subuh = clean(timings.Fajr),
                terbit = clean(timings.Sunrise),
                dzuhur = clean(timings.Dhuhr),
                ashar = clean(timings.Asr),
                maghrib = clean(timings.Maghrib),
                isya = clean(timings.Isha),
            )
        }.getOrDefault(offline)
    }

    private fun indonesianHijriMonth(number: Int?): String? = when (number) {
        1 -> "Muharram"
        2 -> "Safar"
        3 -> "Rabiul Awal"
        4 -> "Rabiul Akhir"
        5 -> "Jumadil Awal"
        6 -> "Jumadil Akhir"
        7 -> "Rajab"
        8 -> "Sya'ban"
        9 -> "Ramadhan"
        10 -> "Syawal"
        11 -> "Dzulqa'dah"
        12 -> "Dzulhijjah"
        else -> null
    }
}
