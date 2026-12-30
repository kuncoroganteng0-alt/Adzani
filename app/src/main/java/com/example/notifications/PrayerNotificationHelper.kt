package com.example.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AdzanSoundType
import com.example.data.model.PrayerKey
import com.example.data.model.PreReminderSoundType
import com.example.data.model.SubuhAdzanSoundType

object PrayerNotificationHelper {
    private const val ADZANI_EMERALD_ARGB = 0xFF0C6B58.toInt()
    private const val ADZANI_GOLD_ARGB = 0xFFC89B3C.toInt()

    const val CHANNEL_PLAYBACK_SILENT_ID = "adzani_playback_silent_v7"
    const val CHANNEL_ADZAN_MAKKAH_ID = "adzani_adzan_makkah_v7"
    const val CHANNEL_ADZAN_MADINAH_ID = "adzani_adzan_madinah_v7"
    const val CHANNEL_ADZAN_ALAQSA_ID = "adzani_adzan_alaqsa_v7"
    const val CHANNEL_ADZAN_ABU_USAMAH_ID = "adzani_adzan_abu_usamah_v7"
    const val CHANNEL_ADZAN_SUBUH_MAKKAH_ID = "adzani_adzan_subuh_makkah_v7"
    const val CHANNEL_ADZAN_SUBUH_MERDU_ID = "adzani_adzan_subuh_merdu_v7"
    const val CHANNEL_ADZAN_SYSTEM_ID = "adzani_adzan_system_v7"
    const val CHANNEL_REMINDER_VOICE_ID = "adzani_reminder_voice_v7"
    const val CHANNEL_REMINDER_VOICE_FEMALE_ID = "adzani_reminder_voice_female_v7"
    const val CHANNEL_REMINDER_RINGTONE_ID = "adzani_reminder_ringtone_v7"
    const val CHANNEL_REMINDER_CHIME_ID = "adzani_reminder_chime_v7"

    fun resolveAdzanRawRes(adzanSound: AdzanSoundType): Int? = when (adzanSound) {
        AdzanSoundType.ADZAN_MAKKAH -> R.raw.adzan_makkah
        AdzanSoundType.ADZAN_MADINAH -> R.raw.adzan_madinah
        AdzanSoundType.ADZAN_ALAQSA -> R.raw.adzan_alaqsa
        AdzanSoundType.ADZAN_ABU_USAMAH -> R.raw.adzan_abu_usamah
        AdzanSoundType.SYSTEM_DEFAULT -> null
    }

    fun resolveSubuhRawRes(
        adzanSound: AdzanSoundType,
        adzanSubuhSound: SubuhAdzanSoundType,
    ): Int? = when (adzanSubuhSound) {
        SubuhAdzanSoundType.SUBUH_MAKKAH -> R.raw.adzan_subuh_makkah
        SubuhAdzanSoundType.SUBUH_MERDU -> R.raw.adzan_subuh_merdu
        SubuhAdzanSoundType.FOLLOW_MAIN -> resolveAdzanRawRes(adzanSound)
    }

    fun resolveEffectiveAdzanRawRes(
        prayerKey: PrayerKey,
        adzanSound: AdzanSoundType,
        adzanSubuhSound: SubuhAdzanSoundType,
    ): Int? = if (prayerKey == PrayerKey.SUBUH) {
        resolveSubuhRawRes(adzanSound, adzanSubuhSound)
    } else {
        resolveAdzanRawRes(adzanSound)
    }

    fun effectiveAdzanLabel(
        prayerKey: PrayerKey,
        adzanSound: AdzanSoundType,
        adzanSubuhSound: SubuhAdzanSoundType,
    ): String = if (prayerKey == PrayerKey.SUBUH && adzanSubuhSound != SubuhAdzanSoundType.FOLLOW_MAIN) {
        adzanSubuhSound.label
    } else {
        adzanSound.label
    }

    fun resolveVoiceOverRawRes(
        prayerKey: PrayerKey,
        isFemale: Boolean = false,
    ): Int = if (isFemale) {
        when (prayerKey) {
            PrayerKey.IMSAK -> R.raw.vo_wanita_imsak
            PrayerKey.SUBUH -> R.raw.vo_wanita_subuh
            PrayerKey.DZUHUR -> R.raw.vo_wanita_dzuhur
            PrayerKey.ASHAR -> R.raw.vo_wanita_ashar
            PrayerKey.MAGHRIB -> R.raw.vo_wanita_maghrib
            PrayerKey.ISYA -> R.raw.vo_wanita_isya
            else -> R.raw.vo_wanita_umum
        }
    } else {
        when (prayerKey) {
            PrayerKey.IMSAK -> R.raw.vo_pengingat_imsak
            PrayerKey.SUBUH -> R.raw.vo_pengingat_subuh
            PrayerKey.DZUHUR -> R.raw.vo_pengingat_dzuhur
            PrayerKey.ASHAR -> R.raw.vo_pengingat_ashar
            PrayerKey.MAGHRIB -> R.raw.vo_pengingat_maghrib
            PrayerKey.ISYA -> R.raw.vo_pengingat_isya
            else -> R.raw.vo_pengingat_umum
        }
    }

    fun resolveAdzanUri(context: Context, adzanSound: AdzanSoundType): Uri {
        val raw = resolveAdzanRawRes(adzanSound)
        return if (raw != null) {
            Uri.parse("android.resource://${context.packageName}/$raw")
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: Uri.parse("android.resource://${context.packageName}/${R.raw.adzan_makkah}")
        }
    }

    fun resolveEffectiveAdzanUri(
        context: Context,
        prayerKey: PrayerKey,
        adzanSound: AdzanSoundType,
        adzanSubuhSound: SubuhAdzanSoundType,
    ): Uri {
        val raw = resolveEffectiveAdzanRawRes(prayerKey, adzanSound, adzanSubuhSound)
        return if (raw != null) {
            Uri.parse("android.resource://${context.packageName}/$raw")
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: Uri.parse("android.resource://${context.packageName}/${R.raw.adzan_makkah}")
        }
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        listOf(
            "sakinah_adzan_channel",
            "sakinah_reminder_channel",
            "sakinah_adzan_merdu_v3",
            "sakinah_adzan_system_v3",
            "sakinah_reminder_voice_v4",
            "sakinah_reminder_ringtone_v3",
            "sakinah_reminder_chime_v3",
            "adzani_playback_silent_v5",
            "adzani_adzan_makkah_v5",
            "adzani_adzan_madinah_v5",
            "adzani_adzan_alaqsa_v5",
            "adzani_adzan_abu_usamah_v5",
            "adzani_adzan_system_v5",
            "adzani_reminder_voice_v5",
            "adzani_reminder_ringtone_v5",
            "adzani_reminder_chime_v5",
            "adzani_playback_silent_v6",
            "adzani_adzan_makkah_v6",
            "adzani_adzan_madinah_v6",
            "adzani_adzan_alaqsa_v6",
            "adzani_adzan_abu_usamah_v6",
            "adzani_adzan_subuh_makkah_v6",
            "adzani_adzan_subuh_merdu_v6",
            "adzani_adzan_system_v6",
            "adzani_reminder_voice_v6",
            "adzani_reminder_ringtone_v6",
            "adzani_reminder_chime_v6",
        ).forEach { manager.deleteNotificationChannel(it) }

        val chimeRawUri = Uri.parse("android.resource://${context.packageName}/${R.raw.nada_dering_pengingat}")
        val voiceFallbackUri = Uri.parse("android.resource://${context.packageName}/${R.raw.vo_pengingat_umum}")
        val voiceFemaleFallbackUri = Uri.parse("android.resource://${context.packageName}/${R.raw.vo_wanita_umum}")
        val subuhMakkahUri = Uri.parse("android.resource://${context.packageName}/${R.raw.adzan_subuh_makkah}")
        val subuhMerduUri = Uri.parse("android.resource://${context.packageName}/${R.raw.adzan_subuh_merdu}")
        val systemNotifUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: chimeRawUri
        val deviceRingtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE) ?: chimeRawUri

        val mediaAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val silentPlaybackChannel = NotificationChannel(
            CHANNEL_PLAYBACK_SILENT_ID,
            "Notifikasi Adzan & Voice Over Otomatis",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Menampilkan notifikasi waktu sholat saat audio Adzan atau Voice Over diputar otomatis"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 350, 150, 350)
            enableLights(true)
            lightColor = ADZANI_EMERALD_ARGB
            setSound(null, null)
        }

        val adzanChannels = listOf(
            Triple(CHANNEL_ADZAN_MAKKAH_ID, "Suara Adzan Makkah", AdzanSoundType.ADZAN_MAKKAH),
            Triple(CHANNEL_ADZAN_MADINAH_ID, "Suara Adzan Madinah", AdzanSoundType.ADZAN_MADINAH),
            Triple(CHANNEL_ADZAN_ALAQSA_ID, "Suara Adzan Al-Aqsa", AdzanSoundType.ADZAN_ALAQSA),
            Triple(CHANNEL_ADZAN_ABU_USAMAH_ID, "Suara Adzan Abu Usamah", AdzanSoundType.ADZAN_ABU_USAMAH),
        ).map { (id, title, type) ->
            NotificationChannel(id, title, NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Notifikasi waktu sholat dengan audio ${type.label}"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 400, 180, 400)
                enableLights(true)
                lightColor = ADZANI_EMERALD_ARGB
                setSound(resolveAdzanUri(context, type), mediaAttrs)
            }
        }

        val subuhMakkahChannel = NotificationChannel(
            CHANNEL_ADZAN_SUBUH_MAKKAH_ID,
            "Suara Khusus Adzan Subuh Makkah",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notifikasi waktu Subuh dengan suara Adzan Subuh Masjidil Haram"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 450, 200, 450)
            enableLights(true)
            lightColor = ADZANI_EMERALD_ARGB
            setSound(subuhMakkahUri, mediaAttrs)
        }

        val subuhMerduChannel = NotificationChannel(
            CHANNEL_ADZAN_SUBUH_MERDU_ID,
            "Suara Khusus Adzan Subuh Merdu",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notifikasi waktu Subuh dengan suara Adzan Subuh pilihan"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 450, 200, 450)
            enableLights(true)
            lightColor = ADZANI_EMERALD_ARGB
            setSound(subuhMerduUri, mediaAttrs)
        }

        val adzanSystemChannel = NotificationChannel(
            CHANNEL_ADZAN_SYSTEM_ID,
            "Notifikasi Waktu Sholat (Nada Sistem)",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notifikasi waktu sholat menggunakan nada sistem"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 400, 180, 400)
            setSound(systemNotifUri, mediaAttrs)
        }

        val reminderVoiceChannel = NotificationChannel(
            CHANNEL_REMINDER_VOICE_ID,
            "Pengingat Sebelum Sholat (Voice Over Pria)",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Pengingat 10 menit sebelum sholat dengan suara Voice Over Pria"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 280, 140, 280)
            setSound(voiceFallbackUri, mediaAttrs)
        }

        val reminderVoiceFemaleChannel = NotificationChannel(
            CHANNEL_REMINDER_VOICE_FEMALE_ID,
            "Pengingat Sebelum Sholat (Voice Over Wanita)",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Pengingat 10 menit sebelum sholat dengan suara Voice Over Wanita"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 280, 140, 280)
            setSound(voiceFemaleFallbackUri, mediaAttrs)
        }

        val reminderRingtoneChannel = NotificationChannel(
            CHANNEL_REMINDER_RINGTONE_ID,
            "Pengingat Pra-Adzan (Nada Dering Ponsel)",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Suara nada dering pengingat 10 menit sebelum waktu sholat"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300, 150, 300)
            setSound(deviceRingtoneUri, mediaAttrs)
        }

        val reminderChimeChannel = NotificationChannel(
            CHANNEL_REMINDER_CHIME_ID,
            "Pengingat Pra-Adzan (Nada Dering Adzani)",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Suara nada dering melodi Adzani 10 menit sebelum waktu sholat"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300, 150, 300)
            setSound(chimeRawUri, mediaAttrs)
        }

        manager.createNotificationChannel(silentPlaybackChannel)
        adzanChannels.forEach { manager.createNotificationChannel(it) }
        manager.createNotificationChannel(subuhMakkahChannel)
        manager.createNotificationChannel(subuhMerduChannel)
        manager.createNotificationChannel(adzanSystemChannel)
        manager.createNotificationChannel(reminderVoiceChannel)
        manager.createNotificationChannel(reminderVoiceFemaleChannel)
        manager.createNotificationChannel(reminderRingtoneChannel)
        manager.createNotificationChannel(reminderChimeChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun buildNotification(
        context: Context,
        prayerKey: PrayerKey,
        cityName: String,
        prayerTime: String,
        isPreReminder: Boolean = false,
        playSound: Boolean = true,
        vibrate: Boolean = true,
        adzanSound: AdzanSoundType = AdzanSoundType.ADZAN_MAKKAH,
        adzanSubuhSound: SubuhAdzanSoundType = SubuhAdzanSoundType.SUBUH_MAKKAH,
        preReminderSound: PreReminderSoundType = PreReminderSoundType.VOICE_REMINDER,
        handledByAudioService: Boolean = false,
        showStopAction: Boolean = false,
    ): Notification {
        ensureChannels(context)

        val notifId = prayerKey.notificationId + (if (isPreReminder) 500 else 0)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val channelId = when {
            handledByAudioService -> CHANNEL_PLAYBACK_SILENT_ID
            isPreReminder && preReminderSound == PreReminderSoundType.VOICE_REMINDER -> CHANNEL_REMINDER_VOICE_ID
            isPreReminder && preReminderSound == PreReminderSoundType.VOICE_REMINDER_FEMALE -> CHANNEL_REMINDER_VOICE_FEMALE_ID
            isPreReminder && preReminderSound == PreReminderSoundType.DEVICE_RINGTONE -> CHANNEL_REMINDER_RINGTONE_ID
            isPreReminder -> CHANNEL_REMINDER_CHIME_ID
            prayerKey == PrayerKey.SUBUH && adzanSubuhSound == SubuhAdzanSoundType.SUBUH_MAKKAH ->
                CHANNEL_ADZAN_SUBUH_MAKKAH_ID
            prayerKey == PrayerKey.SUBUH && adzanSubuhSound == SubuhAdzanSoundType.SUBUH_MERDU ->
                CHANNEL_ADZAN_SUBUH_MERDU_ID
            adzanSound == AdzanSoundType.ADZAN_MAKKAH -> CHANNEL_ADZAN_MAKKAH_ID
            adzanSound == AdzanSoundType.ADZAN_MADINAH -> CHANNEL_ADZAN_MADINAH_ID
            adzanSound == AdzanSoundType.ADZAN_ALAQSA -> CHANNEL_ADZAN_ALAQSA_ID
            adzanSound == AdzanSoundType.ADZAN_ABU_USAMAH -> CHANNEL_ADZAN_ABU_USAMAH_ID
            else -> CHANNEL_ADZAN_SYSTEM_ID
        }

        val soundUri: Uri = when {
            isPreReminder && preReminderSound == PreReminderSoundType.VOICE_REMINDER ->
                Uri.parse("android.resource://${context.packageName}/${resolveVoiceOverRawRes(prayerKey, isFemale = false)}")
            isPreReminder && preReminderSound == PreReminderSoundType.VOICE_REMINDER_FEMALE ->
                Uri.parse("android.resource://${context.packageName}/${resolveVoiceOverRawRes(prayerKey, isFemale = true)}")
            isPreReminder && preReminderSound == PreReminderSoundType.DEVICE_RINGTONE ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: Uri.parse("android.resource://${context.packageName}/${R.raw.nada_dering_pengingat}")
            isPreReminder ->
                Uri.parse("android.resource://${context.packageName}/${R.raw.nada_dering_pengingat}")
            else ->
                resolveEffectiveAdzanUri(context, prayerKey, adzanSound, adzanSubuhSound)
        }

        val (title, body) = when {
            isPreReminder -> {
                val sub = buildString {
                    if (prayerTime.isNotBlank()) append("$prayerTime • ")
                    append("$cityName • Bersiap wudhu")
                }
                "${prayerKey.displayName} dalam 10 menit" to sub
            }

            prayerKey == PrayerKey.SUBUH -> {
                val sub = buildString {
                    if (prayerTime.isNotBlank()) append("$prayerTime • ")
                    append("$cityName • Ash-shalatu khairum minan naum")
                }
                "Waktunya Subuh" to sub
            }

            prayerKey == PrayerKey.IMSAK -> {
                val sub = if (prayerTime.isNotBlank()) "$prayerTime • $cityName" else cityName
                "Waktu Imsak" to sub
            }

            prayerKey == PrayerKey.DHUHA -> {
                val sub = if (prayerTime.isNotBlank()) "$prayerTime • $cityName" else cityName
                "Waktu Dhuha" to sub
            }

            prayerKey == PrayerKey.TAHAJUD -> {
                val sub = if (prayerTime.isNotBlank()) "$prayerTime • $cityName" else cityName
                "Waktu Tahajud" to sub
            }

            else -> {
                val sub = if (prayerTime.isNotBlank()) "$prayerTime • $cityName" else cityName
                "Waktunya ${prayerKey.displayName}" to sub
            }
        }

        val accentColor = if (isPreReminder) ADZANI_GOLD_ARGB else ADZANI_EMERALD_ARGB

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_adzani)
            .setColor(accentColor)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(showStopAction)
            .setAutoCancel(!showStopAction)
            .setContentIntent(contentIntent)

        if (handledByAudioService || !playSound) {
            builder.setSilent(true)
        } else {
            builder.setSound(soundUri)
        }

        if (vibrate) {
            builder.setVibrate(longArrayOf(0, 350, 150, 350))
        }

        if (showStopAction) {
            val stopIntent = Intent(context, PrayerAudioService::class.java).apply {
                action = PrayerAudioService.ACTION_STOP_AUDIO
                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY, prayerKey.name)
                putExtra(PrayerAlarmScheduler.EXTRA_CITY_NAME, cityName)
                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TIME, prayerTime)
                putExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_REMINDER, isPreReminder)
                putExtra(PrayerAlarmScheduler.EXTRA_ADZAN_SOUND, adzanSound.name)
                putExtra(PrayerAlarmScheduler.EXTRA_ADZAN_SUBUH_SOUND, adzanSubuhSound.name)
                putExtra(PrayerAlarmScheduler.EXTRA_PRE_REMINDER_SOUND, preReminderSound.name)
            }
            val stopPendingIntent = PendingIntent.getService(
                context,
                notifId + 2000,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(
                android.R.drawable.ic_media_pause,
                "Hentikan",
                stopPendingIntent,
            )
        }

        return builder.build()
    }

    fun showPrayerNotification(
        context: Context,
        prayerKey: PrayerKey,
        cityName: String,
        prayerTime: String,
        isPreReminder: Boolean = false,
        playSound: Boolean = true,
        vibrate: Boolean = true,
        adzanSound: AdzanSoundType = AdzanSoundType.ADZAN_MAKKAH,
        adzanSubuhSound: SubuhAdzanSoundType = SubuhAdzanSoundType.SUBUH_MAKKAH,
        preReminderSound: PreReminderSoundType = PreReminderSoundType.VOICE_REMINDER,
        handledByAudioService: Boolean = false,
        showStopAction: Boolean = false,
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val notification = buildNotification(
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
            handledByAudioService = handledByAudioService,
            showStopAction = showStopAction,
        )
        val notifId = prayerKey.notificationId + (if (isPreReminder) 500 else 0)
        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }
}
