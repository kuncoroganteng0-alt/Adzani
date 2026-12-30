package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.PrayerKey
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.UUID

object PrayerVoiceAnnouncer {

    fun buildPreReminderMessage(prayerKey: PrayerKey, prayerTime: String = ""): String {
        val timeClause = if (prayerTime.isNotBlank()) " pada pukul $prayerTime" else ""
        return when (prayerKey) {
            PrayerKey.IMSAK ->
                "Assalamu alaikum. Sahabat Adzani, sebentar lagi kita akan memasuki waktu Imsak$timeClause. Mari bersiap menyambut waktu Subuh."
            PrayerKey.DHUHA, PrayerKey.TAHAJUD ->
                "Assalamu alaikum. Sebentar lagi waktu sholat sunnah ${prayerKey.displayName}$timeClause akan segera tiba. Mari bersiap menunaikan ibadah."
            else ->
                "Assalamu alaikum. Sebentar lagi waktu sholat ${prayerKey.displayName}$timeClause akan segera tiba. Mari bersegera mengambil air wudhu."
        }
    }

    suspend fun speakPreReminderAndWait(
        context: Context,
        prayerKey: PrayerKey,
        prayerTime: String = "",
        initialDelayMs: Long = 0L,
        maxTotalMs: Long = 14000L,
    ): Boolean {
        val appContext = context.applicationContext
        val message = buildPreReminderMessage(prayerKey, prayerTime)

        return withTimeoutOrNull(maxTotalMs) {
            val initDeferred = CompletableDeferred<Int>()
            var ttsRef: TextToSpeech? = null

            withContext(Dispatchers.Main.immediate) {
                ttsRef = TextToSpeech(appContext) { status ->
                    if (!initDeferred.isCompleted) {
                        initDeferred.complete(status)
                    }
                }
            }

            try {
                if (initialDelayMs > 0L) {
                    delay(initialDelayMs)
                }
                val status = initDeferred.await()
                val tts = ttsRef
                if (status != TextToSpeech.SUCCESS || tts == null) return@withTimeoutOrNull false

                val doneDeferred = CompletableDeferred<Boolean>()
                val utteranceId = "adzani_pre_${UUID.randomUUID()}"

                withContext(Dispatchers.Main.immediate) {
                    configureIndonesianVoice(tts)
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) {}
                        override fun onDone(id: String?) {
                            if (id == utteranceId && !doneDeferred.isCompleted) {
                                doneDeferred.complete(true)
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(id: String?) {
                            if (id == utteranceId && !doneDeferred.isCompleted) {
                                doneDeferred.complete(false)
                            }
                        }

                        override fun onError(id: String?, errorCode: Int) {
                            if (id == utteranceId && !doneDeferred.isCompleted) {
                                doneDeferred.complete(false)
                            }
                        }
                    })

                    val params = Bundle().apply {
                        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                    }
                    val speakResult = tts.speak(message, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
                    if (speakResult == TextToSpeech.ERROR && !doneDeferred.isCompleted) {
                        doneDeferred.complete(false)
                    }
                }

                doneDeferred.await()
            } finally {
                withContext(Dispatchers.Main.immediate) {
                    runCatching { ttsRef?.stop() }
                    runCatching { ttsRef?.shutdown() }
                }
            }
        } ?: false
    }

    fun createPreviewSpeaker(
        context: Context,
        prayerKey: PrayerKey,
        prayerTime: String = "",
        onComplete: () -> Unit,
    ): TextToSpeech {
        val appContext = context.applicationContext
        val message = buildPreReminderMessage(prayerKey, prayerTime)
        val utteranceId = "adzani_preview_${UUID.randomUUID()}"
        lateinit var tts: TextToSpeech
        tts = TextToSpeech(appContext) { status ->
            if (status != TextToSpeech.SUCCESS) {
                onComplete()
                return@TextToSpeech
            }
            configureIndonesianVoice(tts)
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) {
                    if (id == utteranceId) onComplete()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) {
                    if (id == utteranceId) onComplete()
                }

                override fun onError(id: String?, errorCode: Int) {
                    if (id == utteranceId) onComplete()
                }
            })
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            val result = tts.speak(message, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (result == TextToSpeech.ERROR) {
                onComplete()
            }
        }
        return tts
    }

    private fun configureIndonesianVoice(tts: TextToSpeech) {
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        tts.setSpeechRate(0.92f)
        tts.setPitch(0.96f)

        val candidates = listOf(
            Locale("id", "ID"),
            Locale.forLanguageTag("id-ID"),
            Locale("ms", "MY"),
        )
        for (loc in candidates) {
            if (tts.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE) {
                tts.language = loc
                val bestVoice = runCatching {
                    tts.voices
                        ?.filter { it.locale.language == loc.language }
                        ?.maxByOrNull { it.quality }
                }.getOrNull()
                if (bestVoice != null) {
                    runCatching { tts.voice = bestVoice }
                }
                return
            }
        }
    }
}
