package com.example.notifications

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.annotation.RawRes
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AdzanSoundType
import com.example.data.model.PrayerKey
import com.example.data.model.PreReminderSoundType
import com.example.data.model.SubuhAdzanSoundType
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ServiceAudioStatus(
    val title: String,
    val isPreReminder: Boolean,
)

class PrayerAudioService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var playbackJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var activeNotifContext: ActiveNotifInfo? = null

    private data class ActiveNotifInfo(
        val prayerKey: PrayerKey,
        val cityName: String,
        val prayerTime: String,
        val isPreReminder: Boolean,
        val vibrate: Boolean,
        val adzanSound: AdzanSoundType,
        val adzanSubuhSound: SubuhAdzanSoundType,
        val preReminderSound: PreReminderSoundType,
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (intent.action == ACTION_STOP_AUDIO) {
            stopAudioAndRelease(keepDismissibleNotification = true)
            return START_NOT_STICKY
        }

        val keyName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY)
        val prayerKey = PrayerKey.entries.find { it.name == keyName } ?: PrayerKey.DZUHUR
        val cityName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CITY_NAME) ?: "Indonesia"
        val prayerTime = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TIME) ?: ""
        val isPreReminder = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_REMINDER, false)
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

        val info = ActiveNotifInfo(
            prayerKey = prayerKey,
            cityName = cityName,
            prayerTime = prayerTime,
            isPreReminder = isPreReminder,
            vibrate = vibrate,
            adzanSound = adzanSound,
            adzanSubuhSound = adzanSubuhSound,
            preReminderSound = preReminderSound,
        )
        activeNotifContext = info

        val notifId = prayerKey.notificationId + (if (isPreReminder) 500 else 0)
        val notification = PrayerNotificationHelper.buildNotification(
            context = this,
            prayerKey = prayerKey,
            cityName = cityName,
            prayerTime = prayerTime,
            isPreReminder = isPreReminder,
            playSound = true,
            vibrate = vibrate,
            adzanSound = adzanSound,
            adzanSubuhSound = adzanSubuhSound,
            preReminderSound = preReminderSound,
            handledByAudioService = true,
            showStopAction = true,
        )

        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        ServiceCompat.startForeground(this, notifId, notification, fgsType)

        playbackJob?.cancel()
        releasePlayerOnly()
        requestAudioFocus()

        val activeLabel = PrayerNotificationHelper.effectiveAdzanLabel(prayerKey, adzanSound, adzanSubuhSound)
        _audioStatus.value = ServiceAudioStatus(
            title = if (isPreReminder) {
                "${preReminderSound.label} (${prayerKey.displayName})"
            } else {
                "$activeLabel (${prayerKey.displayName})"
            },
            isPreReminder = isPreReminder,
        )

        playbackJob = serviceScope.launch {
            try {
                if (isPreReminder) {
                    playPreReminderSequence(info)
                } else {
                    playAdzanAudio(info)
                }
            } finally {
                stopAudioAndRelease(keepDismissibleNotification = true)
            }
        }

        return START_NOT_STICKY
    }

    private suspend fun playPreReminderSequence(info: ActiveNotifInfo) {
        when (info.preReminderSound) {
            PreReminderSoundType.VOICE_REMINDER,
            PreReminderSoundType.VOICE_REMINDER_FEMALE -> {
                val isFemale = info.preReminderSound == PreReminderSoundType.VOICE_REMINDER_FEMALE
                playRawAndWait(R.raw.nada_pengantar_pengingat, AudioAttributes.CONTENT_TYPE_MUSIC)
                val voRes = PrayerNotificationHelper.resolveVoiceOverRawRes(info.prayerKey, isFemale = isFemale)
                val playedVo = playRawAndWait(voRes, AudioAttributes.CONTENT_TYPE_SPEECH)
                if (!playedVo) {
                    PrayerVoiceAnnouncer.speakPreReminderAndWait(
                        context = applicationContext,
                        prayerKey = info.prayerKey,
                        prayerTime = info.prayerTime,
                        initialDelayMs = 0L,
                        maxTotalMs = 12000L,
                    )
                }
            }

            PreReminderSoundType.SAKINAH_CHIME -> {
                playRawAndWait(R.raw.nada_dering_pengingat, AudioAttributes.CONTENT_TYPE_MUSIC)
            }

            PreReminderSoundType.DEVICE_RINGTONE -> {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                if (uri != null) {
                    playUriAndWait(uri)
                } else {
                    playRawAndWait(R.raw.nada_dering_pengingat, AudioAttributes.CONTENT_TYPE_MUSIC)
                }
            }
        }
    }

    private suspend fun playAdzanAudio(info: ActiveNotifInfo) {
        val rawRes = PrayerNotificationHelper.resolveEffectiveAdzanRawRes(
            prayerKey = info.prayerKey,
            adzanSound = info.adzanSound,
            adzanSubuhSound = info.adzanSubuhSound,
        )
        if (rawRes != null) {
            playRawAndWait(rawRes, AudioAttributes.CONTENT_TYPE_MUSIC)
        } else {
            val sysUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            if (sysUri != null && playUriAndWait(sysUri)) {
                return
            }
            playRawAndWait(R.raw.adzan_makkah, AudioAttributes.CONTENT_TYPE_MUSIC)
        }
    }

    private suspend fun playRawAndWait(@RawRes rawResId: Int, contentType: Int): Boolean {
        val done = CompletableDeferred<Boolean>()
        val started = RawAudioHelper.prepareAndStartRaw(
            context = applicationContext,
            rawResId = rawResId,
            contentType = AudioAttributes.CONTENT_TYPE_MUSIC,
            onPreparedPlayer = { player -> mediaPlayer = player },
            onCompletion = {
                if (!done.isCompleted) done.complete(true)
            },
            onAllFailed = {
                if (!done.isCompleted) done.complete(false)
            },
            isStillValid = { !done.isCompleted },
        )

        if (!started) return false
        return try {
            done.await()
        } finally {
            releasePlayerOnly()
        }
    }

    private suspend fun playUriAndWait(uri: Uri): Boolean {
        val done = CompletableDeferred<Boolean>()
        val started = runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setVolume(1.0f, 1.0f)
                setDataSource(applicationContext, uri)
                setOnCompletionListener {
                    if (!done.isCompleted) done.complete(true)
                }
                setOnErrorListener { _, _, _ ->
                    if (!done.isCompleted) done.complete(false)
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            true
        }.getOrDefault(false)

        if (!started) return false
        return try {
            done.await()
        } finally {
            releasePlayerOnly()
        }
    }

    private fun stopAudioAndRelease(keepDismissibleNotification: Boolean) {
        playbackJob?.cancel()
        playbackJob = null
        releasePlayerOnly()
        abandonAudioFocus()
        _audioStatus.value = null

        if (keepDismissibleNotification) {
            activeNotifContext?.let { info ->
                PrayerNotificationHelper.showPrayerNotification(
                    context = this,
                    prayerKey = info.prayerKey,
                    cityName = info.cityName,
                    prayerTime = info.prayerTime,
                    isPreReminder = info.isPreReminder,
                    playSound = false,
                    vibrate = false,
                    adzanSound = info.adzanSound,
                    adzanSubuhSound = info.adzanSubuhSound,
                    preReminderSound = info.preReminderSound,
                    handledByAudioService = true,
                    showStopAction = false,
                )
            }
        }
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
        stopSelf()
    }

    private fun releasePlayerOnly() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    private fun requestAudioFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAcceptsDelayedFocusGain(false)
                .build()
            audioFocusRequest = req
            am.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        }
    }

    private fun abandonAudioFocus() {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            audioFocusRequest = null
        } else {
            @Suppress("DEPRECATION")
            am.abandonAudioFocus(null)
        }
    }

    override fun onDestroy() {
        _audioStatus.value = null
        releasePlayerOnly()
        abandonAudioFocus()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY_PRAYER_AUDIO = "com.example.notifications.ACTION_PLAY_PRAYER_AUDIO"
        const val ACTION_STOP_AUDIO = "com.example.notifications.ACTION_STOP_AUDIO"

        private val _audioStatus = MutableStateFlow<ServiceAudioStatus?>(null)
        val audioStatus: StateFlow<ServiceAudioStatus?> = _audioStatus.asStateFlow()

        fun startOrFallback(
            context: Context,
            prayerKey: PrayerKey,
            cityName: String,
            prayerTime: String,
            isPreReminder: Boolean,
            playSound: Boolean,
            vibrate: Boolean,
            adzanSound: AdzanSoundType,
            adzanSubuhSound: SubuhAdzanSoundType = SubuhAdzanSoundType.SUBUH_MAKKAH,
            preReminderSound: PreReminderSoundType,
        ): Boolean {
            val appContext = context.applicationContext
            if (!playSound) {
                PrayerNotificationHelper.showPrayerNotification(
                    context = appContext,
                    prayerKey = prayerKey,
                    cityName = cityName,
                    prayerTime = prayerTime,
                    isPreReminder = isPreReminder,
                    playSound = false,
                    vibrate = vibrate,
                    adzanSound = adzanSound,
                    adzanSubuhSound = adzanSubuhSound,
                    preReminderSound = preReminderSound,
                )
                return false
            }

            val intent = Intent(appContext, PrayerAudioService::class.java).apply {
                action = ACTION_PLAY_PRAYER_AUDIO
                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY, prayerKey.name)
                putExtra(PrayerAlarmScheduler.EXTRA_CITY_NAME, cityName)
                putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TIME, prayerTime)
                putExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_REMINDER, isPreReminder)
                putExtra(PrayerAlarmScheduler.EXTRA_PLAY_SOUND, true)
                putExtra(PrayerAlarmScheduler.EXTRA_VIBRATE, vibrate)
                putExtra(PrayerAlarmScheduler.EXTRA_ADZAN_SOUND, adzanSound.name)
                putExtra(PrayerAlarmScheduler.EXTRA_ADZAN_SUBUH_SOUND, adzanSubuhSound.name)
                putExtra(PrayerAlarmScheduler.EXTRA_PRE_REMINDER_SOUND, preReminderSound.name)
            }

            val started = runCatching {
                ContextCompat.startForegroundService(appContext, intent)
                true
            }.getOrDefault(false)

            if (!started) {
                PrayerNotificationHelper.showPrayerNotification(
                    context = appContext,
                    prayerKey = prayerKey,
                    cityName = cityName,
                    prayerTime = prayerTime,
                    isPreReminder = isPreReminder,
                    playSound = true,
                    vibrate = vibrate,
                    adzanSound = adzanSound,
                    adzanSubuhSound = adzanSubuhSound,
                    preReminderSound = preReminderSound,
                    handledByAudioService = false,
                )
            }
            return started
        }

        fun stopPlayback(context: Context) {
            val appContext = context.applicationContext
            _audioStatus.value = null
            runCatching {
                appContext.stopService(Intent(appContext, PrayerAudioService::class.java))
            }
        }
    }
}
