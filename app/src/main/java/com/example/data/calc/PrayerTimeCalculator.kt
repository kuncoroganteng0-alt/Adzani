package com.example.data.calc

import com.example.data.model.AsrMazhab
import com.example.data.model.CityLocation
import com.example.data.model.DailyPrayerSchedule
import com.example.data.model.NextPrayerInfo
import com.example.data.model.PrayerKey
import com.example.data.model.SunnahPrayerScheduleItem
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Accurate offline astronomical prayer time engine adhering to Kementerian Agama RI (Kemenag):
 * - Fajr (Subuh) angle: 20.0°
 * - Isha (Isya) angle: 18.0°
 * - Imsak: 10 minutes before Subuh
 * - Sunrise (Terbit/Syuruq): -0.833°
 * - Dhuha start: +4.5°
 * - Asr: Syafi'i (shadow factor = 1) or Hanafi (shadow factor = 2)
 * - Ihtiyat safety margin: default +2 minutes (configurable)
 */
object PrayerTimeCalculator {

    private const val FAJR_ANGLE = 20.0
    private const val ISHA_ANGLE = 18.0
    private const val SUNRISE_ANGLE = 0.833
    private const val DHUHA_ANGLE = 4.5

    fun calculateDay(
        date: LocalDate,
        city: CityLocation,
        mazhab: AsrMazhab = AsrMazhab.SYAFII,
        ihtiyatMinutes: Int = 2,
    ): DailyPrayerSchedule {
        val jd = julianDay(date.year, date.monthValue, date.dayOfMonth)
        val lat = city.latitude
        val lon = city.longitude
        val tz = city.timeZone.offsetHours

        val (decl, eqt) = sunPosition(jd)
        val noon = 12.0 + tz - lon / 15.0 - eqt

        val fajrH = hourAngle(lat, decl, -FAJR_ANGLE)
        val sunriseH = hourAngle(lat, decl, -SUNRISE_ANGLE)
        val dhuhaH = hourAngle(lat, decl, DHUHA_ANGLE)
        val asrH = asrHourAngle(lat, decl, mazhab.shadowFactor)
        val maghribH = hourAngle(lat, decl, -SUNRISE_ANGLE)
        val ishaH = hourAngle(lat, decl, -ISHA_ANGLE)

        val ihtiyatHours = ihtiyatMinutes / 60.0

        val subuhHrs = normalizeHours(noon - fajrH + ihtiyatHours)
        val imsakHrs = normalizeHours(subuhHrs - (10.0 / 60.0))
        val terbitHrs = normalizeHours(noon - sunriseH - (ihtiyatMinutes.coerceAtMost(2) / 60.0))
        val dhuhaHrs = normalizeHours(noon - dhuhaH)
        val dzuhurHrs = normalizeHours(noon + ihtiyatHours)
        val asharHrs = normalizeHours(noon + asrH + ihtiyatHours)
        val maghribHrs = normalizeHours(noon + maghribH + ihtiyatHours)
        val isyaHrs = normalizeHours(noon + ishaH + ihtiyatHours)

        // Tahajud (sepertiga malam terakhir): start of last 1/3 between Maghrib and next day's Subuh
        val nextJd = jd + 1.0
        val (nextDecl, nextEqt) = sunPosition(nextJd)
        val nextNoon = 12.0 + tz - lon / 15.0 - nextEqt
        val nextSubuhHrs = normalizeHours(nextNoon - hourAngle(lat, nextDecl, -FAJR_ANGLE) + ihtiyatHours)
        val nightDuration = ((nextSubuhHrs + 24.0) - maghribHrs) % 24.0
        val tahajudHrs = normalizeHours(maghribHrs + (nightDuration * 2.0 / 3.0))

        return DailyPrayerSchedule(
            date = date,
            hijriDate = HijriDateConverter.formatHijri(date),
            city = city,
            sourceLabel = "Standar Kemenag RI",
            isFromNetwork = false,
            imsak = formatTime(imsakHrs),
            subuh = formatTime(subuhHrs),
            terbit = formatTime(terbitHrs),
            dhuha = formatTime(dhuhaHrs),
            dzuhur = formatTime(dzuhurHrs),
            ashar = formatTime(asharHrs),
            maghrib = formatTime(maghribHrs),
            isya = formatTime(isyaHrs),
            tahajud = formatTime(tahajudHrs),
        )
    }

    fun calculateMonth(
        year: Int,
        month: Int,
        city: CityLocation,
        mazhab: AsrMazhab = AsrMazhab.SYAFII,
        ihtiyatMinutes: Int = 2,
    ): List<DailyPrayerSchedule> {
        val firstDay = LocalDate.of(year, month, 1)
        val daysInMonth = firstDay.lengthOfMonth()
        return (1..daysInMonth).map { day ->
            calculateDay(LocalDate.of(year, month, day), city, mazhab, ihtiyatMinutes)
        }
    }

    fun computeNextPrayer(
        schedule: DailyPrayerSchedule,
        tomorrowSchedule: DailyPrayerSchedule,
        now: LocalDateTime,
    ): NextPrayerInfo {
        val ordered = listOf(
            PrayerKey.IMSAK,
            PrayerKey.SUBUH,
            PrayerKey.DZUHUR,
            PrayerKey.ASHAR,
            PrayerKey.MAGHRIB,
            PrayerKey.ISYA,
        )
        val zoneId = ZoneId.of(schedule.city.timeZone.zoneId)
        val nowMillis = now.atZone(zoneId).toInstant().toEpochMilli()

        for (key in ordered) {
            val timeStr = schedule.timeFor(key)
            val parsed = parseLocalTime(timeStr) ?: continue
            val candidate = LocalDateTime.of(schedule.date, parsed)
                .atZone(zoneId).toInstant().toEpochMilli()
            if (candidate > nowMillis) {
                return NextPrayerInfo(key, timeStr, candidate - nowMillis, false)
            }
        }

        // Next day's Imsak or Subuh
        val subuhStr = tomorrowSchedule.subuh
        val subuhTime = parseLocalTime(subuhStr) ?: LocalTime.of(4, 30)
        val tomorrowMillis = LocalDateTime.of(tomorrowSchedule.date, subuhTime)
            .atZone(zoneId).toInstant().toEpochMilli()
        return NextPrayerInfo(
            key = PrayerKey.SUBUH,
            targetTime = subuhStr,
            remainingMillis = (tomorrowMillis - nowMillis).coerceAtLeast(0L),
            isTomorrow = true,
        )
    }

    fun buildSunnahList(schedule: DailyPrayerSchedule, nowTime: LocalTime): List<SunnahPrayerScheduleItem> {
        val dhuhaStart = parseLocalTime(schedule.dhuha) ?: LocalTime.of(6, 15)
        val dzuhurStart = parseLocalTime(schedule.dzuhur) ?: LocalTime.of(12, 0)
        val dhuhaEnd = dzuhurStart.minusMinutes(15)
        val isyaStart = parseLocalTime(schedule.isya) ?: LocalTime.of(19, 10)
        val subuhStart = parseLocalTime(schedule.subuh) ?: LocalTime.of(4, 30)
        val tahajudStart = parseLocalTime(schedule.tahajud) ?: LocalTime.of(2, 0)

        val isDhuhaNow = nowTime.isAfter(dhuhaStart) && nowTime.isBefore(dhuhaEnd)
        val isTahajudNow = nowTime.isAfter(tahajudStart) && nowTime.isBefore(subuhStart)
        val isWitirNow = nowTime.isAfter(isyaStart) || nowTime.isBefore(subuhStart)

        return listOf(
            SunnahPrayerScheduleItem(
                id = "tahajud",
                title = "Sholat Tahajud",
                arabicTitle = "التهجد",
                timeWindow = "${schedule.tahajud} – ${schedule.subuh}",
                rakaat = "Min. 2 rakaat",
                benefit = "Sepertiga malam terakhir, waktu mustajab berdoa.",
                isActiveNow = isTahajudNow,
            ),
            SunnahPrayerScheduleItem(
                id = "dhuha",
                title = "Sholat Dhuha",
                arabicTitle = "الضحى",
                timeWindow = "${schedule.dhuha} – ${formatLocalTime(dhuhaEnd)}",
                rakaat = "2 – 8 rakaat",
                benefit = "Sedekah bagi seluruh persendian dan pembuka rezeki.",
                isActiveNow = isDhuhaNow,
            ),
            SunnahPrayerScheduleItem(
                id = "rawatib",
                title = "Sholat Rawatib",
                arabicTitle = "الرواتب",
                timeWindow = "Qobliyah & Ba'diyah 5 waktu",
                rakaat = "12 rakaat muakkad",
                benefit = "Menyempurnakan sholat fardhu (2 Subuh, 4+2 Dzuhur, 2 Maghrib, 2 Isya).",
            ),
            SunnahPrayerScheduleItem(
                id = "witir",
                title = "Sholat Witir",
                arabicTitle = "الوتر",
                timeWindow = "${schedule.isya} – ${schedule.subuh}",
                rakaat = "Ganjil (1, 3, s.d. 11)",
                benefit = "Penutup sholat malam yang sangat dianjurkan.",
                isActiveNow = isWitirNow,
            ),
        )
    }

    fun parseLocalTime(time: String): LocalTime? {
        val clean = time.trim().take(5)
        val parts = clean.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return LocalTime.of(h, m)
    }

    private fun formatLocalTime(time: LocalTime): String =
        "%02d:%02d".format(time.hour, time.minute)

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d

        val raRad = atan2(cosDeg(e) * sinDeg(l), cosDeg(l))
        var raHrs = Math.toDegrees(raRad) / 15.0
        raHrs = normalizeHours(raHrs)

        val declDeg = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        var eqt = q / 15.0 - raHrs
        while (eqt > 12.0) eqt -= 24.0
        while (eqt < -12.0) eqt += 24.0
        return declDeg to eqt
    }

    private fun hourAngle(lat: Double, decl: Double, altitudeDeg: Double): Double {
        val cosH = (sinDeg(altitudeDeg) - sinDeg(lat) * sinDeg(decl)) /
            (cosDeg(lat) * cosDeg(decl))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped)) / 15.0
    }

    private fun asrHourAngle(lat: Double, decl: Double, shadowFactor: Int): Double {
        val angle = -Math.toDegrees(atan(1.0 / (shadowFactor + tanDeg(abs(lat - decl)))))
        return hourAngle(lat, decl, -angle)
    }

    private fun formatTime(hours: Double): String {
        val totalMinutes = (normalizeHours(hours) * 60.0).roundToInt() % (24 * 60)
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return "%02d:%02d".format(h, m)
    }

    private fun fixAngle(a: Double): Double {
        var x = a % 360.0
        if (x < 0) x += 360.0
        return x
    }

    private fun normalizeHours(h: Double): Double {
        var x = h % 24.0
        if (x < 0) x += 24.0
        return x
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
}
