package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.calc.PrayerTimeCalculator
import com.example.data.model.AdzanSettings
import com.example.data.model.CityLocation
import com.example.data.model.DailyPrayerSchedule
import com.example.data.model.PrayerKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

object PrayerAlarmScheduler {
    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_CITY_NAME = "extra_city_name"
    const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
    const val EXTRA_PLAY_SOUND = "extra_play_sound"
    const val EXTRA_VIBRATE = "extra_vibrate"
    const val EXTRA_ADZAN_SOUND = "extra_adzan_sound"
    const val EXTRA_ADZAN_SUBUH_SOUND = "extra_adzan_subuh_sound"
    const val EXTRA_PRE_REMINDER_SOUND = "extra_pre_reminder_sound"

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun scheduleAllForCity(
        context: Context,
        city: CityLocation,
        settings: AdzanSettings,
        todaySchedule: DailyPrayerSchedule? = null,
    ) {
        PrayerNotificationHelper.ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAll(context, alarmManager)

        val zoneId = ZoneId.of(city.timeZone.zoneId)
        val now = LocalDateTime.now(zoneId)
        val today = LocalDate.now(zoneId)
        val scheduleToday = todaySchedule
            ?: PrayerTimeCalculator.calculateDay(today, city, settings.mazhab, settings.ihtiyatMinutes)
        val scheduleTomorrow =
            PrayerTimeCalculator.calculateDay(today.plusDays(1), city, settings.mazhab, settings.ihtiyatMinutes)

        val exactAllowed = canScheduleExact(context)

        settings.enabledPrayers.forEach { key ->
            val timeToday = PrayerTimeCalculator.parseLocalTime(scheduleToday.timeFor(key))
            val timeTomorrow = PrayerTimeCalculator.parseLocalTime(scheduleTomorrow.timeFor(key))

            val triggerDateTime = when {
                timeToday != null && LocalDateTime.of(today, timeToday).isAfter(now) ->
                    LocalDateTime.of(today, timeToday) to scheduleToday.timeFor(key)
                timeTomorrow != null ->
                    LocalDateTime.of(today.plusDays(1), timeTomorrow) to scheduleTomorrow.timeFor(key)
                else -> null
            } ?: return@forEach

            val triggerMillis = triggerDateTime.first.atZone(zoneId).toInstant().toEpochMilli()
            scheduleAlarm(
                context = context,
                alarmManager = alarmManager,
                requestCode = key.notificationId,
                triggerAtMillis = triggerMillis,
                prayerKey = key,
                cityName = city.name,
                prayerTime = triggerDateTime.second,
                isPreReminder = false,
                playSound = settings.playSound,
                vibrate = settings.vibrate,
                adzanSoundName = settings.adzanSound.name,
                adzanSubuhSoundName = settings.adzanSubuhSound.name,
                preReminderSoundName = settings.preReminderSound.name,
                exactAllowed = exactAllowed,
            )

            // Optional 10-minute pre-adzan reminder for obligatory prayers
            if (settings.preAdzanReminder && key.isObligatory) {
                val preMillis = triggerMillis - 10 * 60 * 1000L
                val nowMillis = now.atZone(zoneId).toInstant().toEpochMilli()
                if (preMillis > nowMillis) {
                    scheduleAlarm(
                        context = context,
                        alarmManager = alarmManager,
                        requestCode = key.notificationId + 500,
                        triggerAtMillis = preMillis,
                        prayerKey = key,
                        cityName = city.name,
                        prayerTime = triggerDateTime.second,
                        isPreReminder = true,
                        playSound = settings.playSound,
                        vibrate = settings.vibrate,
                        adzanSoundName = settings.adzanSound.name,
                        adzanSubuhSoundName = settings.adzanSubuhSound.name,
                        preReminderSoundName = settings.preReminderSound.name,
                        exactAllowed = exactAllowed,
                    )
                }
            }
        }
    }

    private fun scheduleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        prayerKey: PrayerKey,
        cityName: String,
        prayerTime: String,
        isPreReminder: Boolean,
        playSound: Boolean,
        vibrate: Boolean,
        adzanSoundName: String,
        adzanSubuhSoundName: String,
        preReminderSoundName: String,
        exactAllowed: Boolean,
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_KEY, prayerKey.name)
            putExtra(EXTRA_CITY_NAME, cityName)
            putExtra(EXTRA_PRAYER_TIME, prayerTime)
            putExtra(EXTRA_IS_PRE_REMINDER, isPreReminder)
            putExtra(EXTRA_PLAY_SOUND, playSound)
            putExtra(EXTRA_VIBRATE, vibrate)
            putExtra(EXTRA_ADZAN_SOUND, adzanSoundName)
            putExtra(EXTRA_ADZAN_SUBUH_SOUND, adzanSubuhSoundName)
            putExtra(EXTRA_PRE_REMINDER_SOUND, preReminderSoundName)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching {
            if (exactAllowed) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }
    }

    private fun cancelAll(context: Context, alarmManager: AlarmManager) {
        PrayerKey.entries.forEach { key ->
            listOf(key.notificationId, key.notificationId + 500).forEach { code ->
                val pi = PendingIntent.getBroadcast(
                    context,
                    code,
                    Intent(context, PrayerAlarmReceiver::class.java),
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                )
                if (pi != null) {
                    alarmManager.cancel(pi)
                    pi.cancel()
                }
            }
        }
    }
}
