package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.RawRes
import com.example.R
import com.example.data.model.AdzanSoundType
import com.example.data.model.PrayerKey
import com.example.data.model.PreReminderSoundType
import com.example.data.model.SubuhAdzanSoundType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PreviewSoundKind {
    NONE,
    ADZAN,
    ADZAN_SUBUH,
    PRE_REMINDER,
}

class AdzanSoundPlayer {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var playbackToken: Long = 0L
    private val _activePreview = MutableStateFlow(PreviewSoundKind.NONE)
    val activePreview: StateFlow<PreviewSoundKind> = _activePreview.asStateFlow()

    fun toggleAdzanPreview(context: Context, adzanSound: AdzanSoundType) {
        if (_activePreview.value == PreviewSoundKind.ADZAN) {
            stop(context)
            return
        }
        val rawRes = PrayerNotificationHelper.resolveAdzanRawRes(adzanSound)
        if (rawRes != null) {
            playRaw(context, rawRes, PreviewSoundKind.ADZAN, AudioAttributes.CONTENT_TYPE_MUSIC)
        } else {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            if (uri != null) {
                playUri(context, uri, PreviewSoundKind.ADZAN)
            } else {
                playRaw(context, R.raw.adzan_makkah, PreviewSoundKind.ADZAN, AudioAttributes.CONTENT_TYPE_MUSIC)
            }
        }
    }

    fun toggleSubuhAdzanPreview(
        context: Context,
        adzanSound: AdzanSoundType,
        adzanSubuhSound: SubuhAdzanSoundType,
    ) {
        if (_activePreview.value == PreviewSoundKind.ADZAN_SUBUH) {
            stop(context)
            return
        }
        val rawRes = PrayerNotificationHelper.resolveSubuhRawRes(adzanSound, adzanSubuhSound)
        if (rawRes != null) {
            playRaw(context, rawRes, PreviewSoundKind.ADZAN_SUBUH, AudioAttributes.CONTENT_TYPE_MUSIC)
        } else {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            if (uri != null) {
                playUri(context, uri, PreviewSoundKind.ADZAN_SUBUH)
            } else {
                playRaw(context, R.raw.adzan_subuh_makkah, PreviewSoundKind.ADZAN_SUBUH, AudioAttributes.CONTENT_TYPE_MUSIC)
            }
        }
    }

    fun toggleReminderPreview(
        context: Context,
        reminderSound: PreReminderSoundType,
        prayerKey: PrayerKey = PrayerKey.DZUHUR,
    ) {
        if (_activePreview.value == PreviewSoundKind.PRE_REMINDER) {
            stop(context)
            return
        }
        when (reminderSound) {
            PreReminderSoundType.VOICE_REMINDER -> {
                playVoiceReminderSequence(context, prayerKey, isFemale = false)
            }

            PreReminderSoundType.VOICE_REMINDER_FEMALE -> {
                playVoiceReminderSequence(context, prayerKey, isFemale = true)
            }

            PreReminderSoundType.SAKINAH_CHIME -> {
                playRaw(
                    context,
                    R.raw.nada_dering_pengingat,
                    PreviewSoundKind.PRE_REMINDER,
                    AudioAttributes.CONTENT_TYPE_MUSIC,
                )
            }

            PreReminderSoundType.DEVICE_RINGTONE -> {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                if (uri != null) {
                    playUri(context, uri, PreviewSoundKind.PRE_REMINDER)
                } else {
                    playRaw(
                        context,
                        R.raw.nada_dering_pengingat,
                        PreviewSoundKind.PRE_REMINDER,
                        AudioAttributes.CONTENT_TYPE_MUSIC,
                    )
                }
            }
        }
    }

    private fun playVoiceReminderSequence(
        context: Context,
        prayerKey: PrayerKey,
        isFemale: Boolean,
    ) {
        stop(context)
        val appContext = context.applicationContext
        ActiveAudioCoordinator.claim(this) { mainHandler.post { stop(appContext) } }
        val token = ++playbackToken
        requestFocus(appContext)
        _activePreview.value = PreviewSoundKind.PRE_REMINDER

        val startedChime = playRawInternal(
            context = appContext,
            rawResId = R.raw.nada_pengantar_pengingat,
            token = token,
            onFinish = {
                if (token == playbackToken && _activePreview.value == PreviewSoundKind.PRE_REMINDER) {
                    val voRes = PrayerNotificationHelper.resolveVoiceOverRawRes(prayerKey, isFemale = isFemale)
                    val ok = playRawInternal(
                        context = appContext,
                        rawResId = voRes,
                        token = token,
                        onFinish = { if (token == playbackToken) stop(appContext) },
                    )
                    if (!ok && token == playbackToken) stop(appContext)
                }
            },
        )

        if (!startedChime && token == playbackToken) {
            val voRes = PrayerNotificationHelper.resolveVoiceOverRawRes(prayerKey, isFemale = isFemale)
            if (!playRawInternal(
                    context = appContext,
                    rawResId = voRes,
                    token = token,
                    onFinish = { if (token == playbackToken) stop(appContext) },
                )
            ) {
                stop(appContext)
            }
        }
    }

    private fun playRaw(
        context: Context,
        @RawRes rawResId: Int,
        kind: PreviewSoundKind,
        @Suppress("UNUSED_PARAMETER") contentType: Int,
    ) {
        stop(context)
        val appContext = context.applicationContext
        ActiveAudioCoordinator.claim(this) { mainHandler.post { stop(appContext) } }
        val token = ++playbackToken
        requestFocus(appContext)
        _activePreview.value = kind
        val ok = playRawInternal(
            context = appContext,
            rawResId = rawResId,
            token = token,
            onFinish = { if (token == playbackToken) stop(appContext) },
        )
        if (!ok && token == playbackToken) stop(appContext)
    }

    private fun playRawInternal(
        context: Context,
        @RawRes rawResId: Int,
        token: Long,
        onFinish: () -> Unit,
    ): Boolean {
        releasePlayerOnly()
        return RawAudioHelper.prepareAndStartRaw(
            context = context,
            rawResId = rawResId,
            contentType = AudioAttributes.CONTENT_TYPE_MUSIC,
            onPreparedPlayer = { player -> mediaPlayer = player },
            onCompletion = { mainHandler.post { onFinish() } },
            onAllFailed = { mainHandler.post { onFinish() } },
            isStillValid = { token == playbackToken },
        )
    }

    private fun playUri(context: Context, uri: Uri, kind: PreviewSoundKind) {
        stop(context)
        val appContext = context.applicationContext
        ActiveAudioCoordinator.claim(this) { mainHandler.post { stop(appContext) } }
        val token = ++playbackToken
        requestFocus(appContext)
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(RawAudioHelper.buildMediaAttributes(AudioAttributes.CONTENT_TYPE_MUSIC))
                setVolume(1.0f, 1.0f)
                setDataSource(appContext, uri)
                setOnCompletionListener { mainHandler.post { if (token == playbackToken) stop(appContext) } }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "playUri error what=$what extra=$extra uri=$uri")
                    mainHandler.post { if (token == playbackToken) stop(appContext) }
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            _activePreview.value = kind
        }.onFailure {
            Log.e(TAG, "playUri failed uri=$uri: ${it.message}")
            stop(appContext)
        }
    }

    private fun requestFocus(context: Context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(RawAudioHelper.buildMediaAttributes(AudioAttributes.CONTENT_TYPE_MUSIC))
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            }
        }
    }

    private fun releasePlayerOnly() {
        val mp = mediaPlayer
        mediaPlayer = null
        RawAudioHelper.safeRelease(mp)
    }

    fun stop(context: Context? = null) {
        playbackToken++
        releasePlayerOnly()
        ActiveAudioCoordinator.release(this)
        if (context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioFocusRequest?.let { runCatching { am?.abandonAudioFocusRequest(it) } }
            audioFocusRequest = null
        }
        _activePreview.value = PreviewSoundKind.NONE
    }

    companion object {
        private const val TAG = "AdzanSoundPlayer"
    }
}
