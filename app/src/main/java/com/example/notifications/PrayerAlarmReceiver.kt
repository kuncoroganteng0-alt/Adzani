package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppPreferences
import com.example.data.model.AdzanSoundType
import com.example.data.model.PrayerKey
import com.example.data.model.PreReminderSoundType
import com.example.data.model.SubuhAdzanSoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val keyName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY) ?: return
        val prayerKey = PrayerKey.entries.find { it.name == keyName } ?: return
        val cityName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CITY_NAME) ?: "Indonesia"
        val prayerTime = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TIME) ?: ""
        val isPreReminder = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_REMINDER, false)
        val playSound = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_PLAY_SOUND, true)
        val vibrate = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_VIBRATE, true)
        val adzanSound = AdzanSoundType.fromStoredName(
            intent.getStringExtra(PrayerAlarmScheduler.EXTRA_ADZAN_SOUND)
        )
        val adzanSubuhSound = SubuhAdzanSoundType.fromStoredName(
            intent.getStringExtra(PrayerAlarmScheduler.EXTRA_ADZAN_SUBUH_SOUND)
        )
        val preReminderSound = PreReminderSoundType.entries.find {
            it.name == intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRE_REMINDER_SOUND)
        } ?: PreReminderSoundType.VOICE_REMINDER

        // Display prayer notification and auto-play Adzan or Voice Over reminder via ForegroundService
        PrayerAudioService.startOrFallback(
            context = context,
            prayerKey = prayerKey,
            cityName = cityName,
            prayerTime = prayerTime,
            isPreReminder = isPreReminder,
            playSound = playSound,
            vibrate = vibrate,
            adzanSound = adzanSound,
            adzanSubuhSound = adzanSubuhSound,
            preReminderSound = preReminderSound,
        )

        // Reschedule next day's alarms automatically
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appContext = context.applicationContext
                val prefs = AppPreferences(appContext)
                val city = prefs.selectedCityFlow.first()
                val settings = prefs.adzanSettingsFlow.first()
                PrayerAlarmScheduler.scheduleAllForCity(appContext, city, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
