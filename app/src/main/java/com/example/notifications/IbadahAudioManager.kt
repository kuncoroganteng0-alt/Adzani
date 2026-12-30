package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.annotation.RawRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.Executors

data class IbadahAudioTrack(
    val id: String,
    val title: String,
    @RawRes val rawResId: Int? = null,
    val ttsArabicText: String? = null,
    val ttsIndonesianText: String? = null,
    val preferArabicTts: Boolean = true,
)

data class IbadahAudioState(
    val currentTrackId: String? = null,
    val currentTitle: String? = null,
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isPlaylistMode: Boolean = false,
    val isTtsPlayback: Boolean = false,
    val currentIndex: Int = 0,
    val totalTracks: Int = 0,
) {
    val isActive: Boolean get() = currentTrackId != null
}

class IbadahAudioManager {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var ttsInitFailed: Boolean = false
    private var pendingTtsAction: (() -> Unit)? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var playlist: List<IbadahAudioTrack> = emptyList()
    private var currentIdx: Int = 0
    private var appContext: Context? = null
    private var activeUtteranceId: String? = null
    private var playbackToken: Long = 0L
    private var ttsTimeoutRunnable: Runnable? = null

    private val _state = MutableStateFlow(IbadahAudioState())
    val state: StateFlow<IbadahAudioState> = _state.asStateFlow()

    fun toggleSingle(
        context: Context,
        track: IbadahAudioTrack,
        onUnavailable: (() -> Unit)? = null,
    ) {
        val current = _state.value
        if (current.currentTrackId == track.id && !current.isPlaylistMode) {
            if (current.isTtsPlayback || current.isPreparing) {
                stop()
            } else {
                togglePauseResume()
            }
            return
        }
        appContext = context.applicationContext
        playlist = listOf(track)
        currentIdx = 0
        playAtIndex(index = 0, isPlaylist = false, onUnavailable = onUnavailable)
    }

    fun startPlaylist(
        context: Context,
        tracks: List<IbadahAudioTrack>,
        startIndex: Int = 0,
        onUnavailable: (() -> Unit)? = null,
    ) {
        if (tracks.isEmpty()) return
        appContext = context.applicationContext
        playlist = tracks
        currentIdx = startIndex.coerceIn(0, tracks.lastIndex)
        playAtIndex(index = currentIdx, isPlaylist = true, onUnavailable = onUnavailable)
    }

    fun togglePauseResume() {
        val cur = _state.value
        if (!cur.isActive) return
        if (cur.isTtsPlayback || cur.isPreparing) {
            stop()
            return
        }
        val mp = mediaPlayer ?: run {
            playAtIndex(currentIdx, cur.isPlaylistMode)
            return
        }
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = cur.copy(isPlaying = false, isPaused = true)
            } else {
                appContext?.let { requestFocus(it) }
                ActiveAudioCoordinator.claim(this) { mainHandler.post { stop() } }
                mp.setVolume(1.0f, 1.0f)
                mp.start()
                _state.value = cur.copy(isPlaying = true, isPaused = false)
            }
        }.onFailure {
            Log.e(TAG, "togglePauseResume failed: ${it.message}")
            playAtIndex(currentIdx, cur.isPlaylistMode)
        }
    }

    fun nextTrack() {
        if (playlist.isEmpty()) return
        if (currentIdx < playlist.lastIndex) {
            currentIdx += 1
            playAtIndex(currentIdx, _state.value.isPlaylistMode)
        } else {
            stop()
        }
    }

    fun previousTrack() {
        if (playlist.isEmpty()) return
        if (currentIdx > 0) {
            currentIdx -= 1
            playAtIndex(currentIdx, _state.value.isPlaylistMode)
        } else {
            playAtIndex(0, _state.value.isPlaylistMode)
        }
    }

    private fun playAtIndex(
        index: Int,
        isPlaylist: Boolean,
        onUnavailable: (() -> Unit)? = null,
    ) {
        val ctx = appContext ?: return
        val track = playlist.getOrNull(index) ?: run {
            stop()
            return
        }

        ActiveAudioCoordinator.claim(this) { mainHandler.post { stop() } }
        val token = ++playbackToken
        cancelTtsTimeout()
        releaseMediaPlayerOnly()
        stopTtsOnly()
        requestFocus(ctx)

        if (RawAudioHelper.isMediaVolumeMuted(ctx)) {
            Log.w(TAG, "Device STREAM_MUSIC volume is 0 when playing '${track.title}'")
        }

        if (track.rawResId != null) {
            val started = playRawResource(ctx, track, track.rawResId, index, isPlaylist, token, onUnavailable)
            if (started) {
                _state.value = IbadahAudioState(
                    currentTrackId = track.id,
                    currentTitle = track.title,
                    isPreparing = false,
                    isPlaying = true,
                    isPaused = false,
                    isPlaylistMode = isPlaylist,
                    isTtsPlayback = false,
                    currentIndex = index,
                    totalTracks = playlist.size,
                )
                return
            }
        }

        speakWithTtsOrStream(ctx, track, index, isPlaylist, token, onUnavailable)
    }

    private fun playRawResource(
        ctx: Context,
        track: IbadahAudioTrack,
        @RawRes rawResId: Int,
        index: Int,
        isPlaylist: Boolean,
        token: Long,
        onUnavailable: (() -> Unit)?,
    ): Boolean {
        return RawAudioHelper.prepareAndStartRaw(
            context = ctx,
            rawResId = rawResId,
            contentType = AudioAttributes.CONTENT_TYPE_MUSIC,
            onPreparedPlayer = { player ->
                mediaPlayer = player
            },
            onCompletion = {
                mainHandler.post {
                    if (token == playbackToken) advanceOrStop(index, isPlaylist)
                }
            },
            onAllFailed = {
                mainHandler.post {
                    if (token == playbackToken) {
                        releaseMediaPlayerOnly()
                        speakWithTtsOrStream(ctx, track, index, isPlaylist, token, onUnavailable)
                    }
                }
            },
            isStillValid = { token == playbackToken },
        )
    }

    private fun speakWithTtsOrStream(
        ctx: Context,
        track: IbadahAudioTrack,
        index: Int,
        isPlaylist: Boolean,
        token: Long,
        onUnavailable: (() -> Unit)?,
    ) {
        val arabicCandidate = track.ttsArabicText?.trim().orEmpty()
        val indoCandidate = track.ttsIndonesianText?.trim().orEmpty()
        if (arabicCandidate.isEmpty() && indoCandidate.isEmpty()) {
            stop()
            onUnavailable?.invoke()
            return
        }

        val (streamText, streamLang) = when {
            track.preferArabicTts && arabicCandidate.isNotEmpty() -> arabicCandidate to "ar"
            !track.preferArabicTts && indoCandidate.isNotEmpty() -> indoCandidate to "id"
            indoCandidate.isNotEmpty() -> indoCandidate to "id"
            else -> arabicCandidate to "ar"
        }

        _state.value = IbadahAudioState(
            currentTrackId = track.id,
            currentTitle = track.title,
            isPreparing = true,
            isPlaying = false,
            isPaused = false,
            isPlaylistMode = isPlaylist,
            isTtsPlayback = false,
            currentIndex = index,
            totalTracks = playlist.size,
        )

        // First prefer reliable cached HTTP TTS voice MP3 for crisp consistent audio on ALL devices/emulators
        // (especially emulators missing Arabic/Indonesian voice packs), falling back to local Android TTS if offline.
        playCachedStreamedTtsChunks(
            ctx = ctx,
            track = track,
            text = streamText,
            langCode = streamLang,
            playlistIndex = index,
            isPlaylist = isPlaylist,
            token = token,
            onNetworkFailure = {
                if (token == playbackToken) {
                    if (streamLang == "ar" && indoCandidate.isNotEmpty()) {
                        playCachedStreamedTtsChunks(
                            ctx = ctx,
                            track = track,
                            text = indoCandidate,
                            langCode = "id",
                            playlistIndex = index,
                            isPlaylist = isPlaylist,
                            token = token,
                            onNetworkFailure = {
                                if (token == playbackToken) {
                                    speakWithLocalTts(ctx, track, arabicCandidate, indoCandidate, index, isPlaylist, token, onUnavailable)
                                }
                            },
                            onUnavailable = {
                                if (token == playbackToken) {
                                    fallbackToLocalOrNotify(ctx, track, arabicCandidate, indoCandidate, index, isPlaylist, token, onUnavailable)
                                }
                            },
                        )
                    } else {
                        speakWithLocalTts(ctx, track, arabicCandidate, indoCandidate, index, isPlaylist, token, onUnavailable)
                    }
                }
            },
            onUnavailable = {
                if (token == playbackToken) {
                    fallbackToLocalOrNotify(ctx, track, arabicCandidate, indoCandidate, index, isPlaylist, token, onUnavailable)
                }
            },
        )
    }

    private fun fallbackToLocalOrNotify(
        ctx: Context,
        track: IbadahAudioTrack,
        arabicCandidate: String,
        indoCandidate: String,
        index: Int,
        isPlaylist: Boolean,
        token: Long,
        onUnavailable: (() -> Unit)?,
    ) {
        if (!ttsInitFailed) {
            speakWithLocalTts(ctx, track, arabicCandidate, indoCandidate, index, isPlaylist, token, onUnavailable)
        } else {
            stop()
            onUnavailable?.invoke()
        }
    }

    private fun speakWithLocalTts(
        ctx: Context,
        track: IbadahAudioTrack,
        arabicCandidate: String,
        indoCandidate: String,
        index: Int,
        isPlaylist: Boolean,
        token: Long,
        onUnavailable: (() -> Unit)?,
    ) {
        val speakBlock: () -> Unit = {
            if (token == playbackToken) {
                val engine = tts
                if (engine == null || !ttsReady) {
                    stop()
                    onUnavailable?.invoke()
                } else {
                    val arLocale = Locale.forLanguageTag("ar")
                    val idLocale = Locale.forLanguageTag("id-ID")
                    val arAvailable = runCatching {
                        engine.isLanguageAvailable(arLocale) >= TextToSpeech.LANG_AVAILABLE
                    }.getOrDefault(false)
                    val idAvailable = runCatching {
                        engine.isLanguageAvailable(idLocale) >= TextToSpeech.LANG_AVAILABLE
                    }.getOrDefault(false)

                    val chosen: Pair<String, Locale>? = when {
                        track.preferArabicTts && arabicCandidate.isNotEmpty() && arAvailable ->
                            arabicCandidate to arLocale
                        !track.preferArabicTts && indoCandidate.isNotEmpty() && idAvailable ->
                            indoCandidate to idLocale
                        indoCandidate.isNotEmpty() && idAvailable ->
                            indoCandidate to idLocale
                        arabicCandidate.isNotEmpty() && arAvailable ->
                            arabicCandidate to arLocale
                        else -> null
                    }

                    if (chosen == null) {
                        stop()
                        onUnavailable?.invoke()
                    } else {
                        val (textToSpeak, targetLocale) = chosen
                        runCatching {
                            engine.language = targetLocale
                            engine.setSpeechRate(if (targetLocale.language == "ar") 0.88f else 0.96f)
                            engine.setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build()
                            )
                        }

                        _state.value = IbadahAudioState(
                            currentTrackId = track.id,
                            currentTitle = track.title,
                            isPreparing = false,
                            isPlaying = true,
                            isPaused = false,
                            isPlaylistMode = isPlaylist,
                            isTtsPlayback = true,
                            currentIndex = index,
                            totalTracks = playlist.size,
                        )

                        val uttId = "adzani_tts_${track.id}_${System.currentTimeMillis()}"
                        activeUtteranceId = uttId
                        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) = Unit
                            override fun onDone(utteranceId: String?) {
                                mainHandler.post {
                                    if (token != playbackToken || activeUtteranceId != utteranceId) return@post
                                    advanceOrStop(index, isPlaylist)
                                }
                            }
                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                mainHandler.post {
                                    if (token == playbackToken && activeUtteranceId == utteranceId) {
                                        stop()
                                        onUnavailable?.invoke()
                                    }
                                }
                            }
                            override fun onError(utteranceId: String?, errorCode: Int) {
                                mainHandler.post {
                                    if (token == playbackToken && activeUtteranceId == utteranceId) {
                                        stop()
                                        onUnavailable?.invoke()
                                    }
                                }
                            }
                        })

                        val chunks = splitForTts(textToSpeak, maxLen = 1800)
                        var speakResult = TextToSpeech.SUCCESS
                        chunks.forEachIndexed { chunkIndex, chunk ->
                            val mode = if (chunkIndex == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                            val chunkId = if (chunkIndex == chunks.lastIndex) uttId else "${uttId}_part_$chunkIndex"
                            val res = runCatching { engine.speak(chunk, mode, null, chunkId) }.getOrDefault(TextToSpeech.ERROR)
                            if (res == TextToSpeech.ERROR) speakResult = TextToSpeech.ERROR
                        }
                        if (speakResult == TextToSpeech.ERROR) {
                            stop()
                            onUnavailable?.invoke()
                        }
                    }
                }
            }
        }

        if (tts != null && ttsReady) {
            speakBlock()
        } else {
            pendingTtsAction = speakBlock
            val timeout = Runnable {
                if (token == playbackToken && !ttsReady) {
                    pendingTtsAction = null
                    stop()
                    onUnavailable?.invoke()
                }
            }
            ttsTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, 2500L)

            if (tts == null) {
                runCatching {
                    tts = TextToSpeech(ctx.applicationContext) { status ->
                        mainHandler.post {
                            cancelTtsTimeout()
                            ttsReady = status == TextToSpeech.SUCCESS
                            if (!ttsReady) ttsInitFailed = true
                            val action = pendingTtsAction
                            pendingTtsAction = null
                            if (action != null && token == playbackToken) {
                                if (ttsReady) action() else {
                                    stop()
                                    onUnavailable?.invoke()
                                }
                            }
                        }
                    }
                }.onFailure {
                    cancelTtsTimeout()
                    ttsInitFailed = true
                    pendingTtsAction = null
                    stop()
                    onUnavailable?.invoke()
                }
            }
        }
    }

    private fun playCachedStreamedTtsChunks(
        ctx: Context,
        track: IbadahAudioTrack,
        text: String,
        langCode: String,
        playlistIndex: Int,
        isPlaylist: Boolean,
        token: Long,
        onNetworkFailure: (() -> Unit)? = null,
        onUnavailable: (() -> Unit)? = null,
    ) {
        val cleanChunks = splitForTts(text.replace(Regex("\\s+"), " ").trim(), maxLen = 180)
            .filter { it.isNotBlank() }
        if (cleanChunks.isEmpty()) {
            stop()
            onUnavailable?.invoke()
            return
        }

        playCachedChunk(
            ctx = ctx,
            track = track,
            chunks = cleanChunks,
            chunkIdx = 0,
            langCode = langCode,
            playlistIndex = playlistIndex,
            isPlaylist = isPlaylist,
            token = token,
            onNetworkFailure = onNetworkFailure,
            onUnavailable = onUnavailable,
        )
    }

    private fun playCachedChunk(
        ctx: Context,
        track: IbadahAudioTrack,
        chunks: List<String>,
        chunkIdx: Int,
        langCode: String,
        playlistIndex: Int,
        isPlaylist: Boolean,
        token: Long,
        onNetworkFailure: (() -> Unit)?,
        onUnavailable: (() -> Unit)?,
    ) {
        if (token != playbackToken) return
        val chunk = chunks.getOrNull(chunkIdx) ?: run {
            advanceOrStop(playlistIndex, isPlaylist)
            return
        }

        ioExecutor.execute {
            val file = downloadOrGetCachedTtsMp3(ctx, langCode, chunk)
            mainHandler.post {
                if (token != playbackToken) return@post
                if (file == null || !file.exists() || file.length() < 200L) {
                    if (chunkIdx == 0 && onNetworkFailure != null) {
                        onNetworkFailure()
                    } else {
                        stop()
                        onUnavailable?.invoke()
                    }
                    return@post
                }

                releaseMediaPlayerOnly()
                val played = runCatching {
                    val mp = MediaPlayer()
                    mp.setAudioAttributes(RawAudioHelper.buildMediaAttributes(AudioAttributes.CONTENT_TYPE_MUSIC))
                    java.io.FileInputStream(file).use { fis ->
                        mp.setDataSource(fis.fd)
                    }
                    mp.setOnCompletionListener {
                        mainHandler.post {
                            if (token != playbackToken) return@post
                            if (chunkIdx < chunks.lastIndex) {
                                playCachedChunk(
                                    ctx, track, chunks, chunkIdx + 1, langCode,
                                    playlistIndex, isPlaylist, token, onNetworkFailure = null, onUnavailable = onUnavailable
                                )
                            } else {
                                advanceOrStop(playlistIndex, isPlaylist)
                            }
                        }
                    }
                    mp.setOnErrorListener { _, what, extra ->
                        Log.e(TAG, "Cached TTS MediaPlayer error what=$what extra=$extra file=${file.name}")
                        mainHandler.post {
                            if (token == playbackToken) {
                                runCatching { file.delete() }
                                stop()
                                onUnavailable?.invoke()
                            }
                        }
                        true
                    }
                    mp.prepare()
                    mp.setVolume(1.0f, 1.0f)
                    mp.start()
                    mediaPlayer = mp
                    _state.value = IbadahAudioState(
                        currentTrackId = track.id,
                        currentTitle = track.title,
                        isPreparing = false,
                        isPlaying = true,
                        isPaused = false,
                        isPlaylistMode = isPlaylist,
                        isTtsPlayback = false,
                        currentIndex = playlistIndex,
                        totalTracks = playlist.size,
                    )
                    true
                }.onFailure {
                    Log.e(TAG, "playCachedChunk failed: ${it.message}")
                }.getOrDefault(false)

                if (!played) {
                    if (chunkIdx == 0 && onNetworkFailure != null) {
                        onNetworkFailure()
                    } else {
                        stop()
                        onUnavailable?.invoke()
                    }
                }
            }
        }
    }

    private fun downloadOrGetCachedTtsMp3(ctx: Context, langCode: String, chunk: String): File? {
        return runCatching {
            val cacheDir = File(ctx.cacheDir, "adzani_tts_cache").apply { mkdirs() }
            val key = sha256("${langCode}_$chunk")
            val target = File(cacheDir, "$key.mp3")
            if (target.exists() && target.length() > 200L) {
                return@runCatching target
            }

            val encoded = URLEncoder.encode(chunk, "UTF-8")
            val endpoints = listOf(
                "https://translate.google.com/translate_tts?ie=UTF-8&client=tw-ob&tl=$langCode&q=$encoded",
                "https://translate.googleapis.com/translate_tts?ie=UTF-8&client=gtx&tl=$langCode&q=$encoded",
            )
            for (endpoint in endpoints) {
                val downloaded = tryDownloadTtsEndpoint(cacheDir, key, target, endpoint, langCode, chunk.length)
                if (downloaded != null) return@runCatching downloaded
            }
            null
        }.onFailure {
            Log.e(TAG, "downloadOrGetCachedTtsMp3 failed: ${it.message}")
        }.getOrNull()
    }

    private fun tryDownloadTtsEndpoint(
        cacheDir: File,
        key: String,
        target: File,
        urlString: String,
        langCode: String,
        chunkLen: Int,
    ): File? {
        return runCatching {
            val url = URL(urlString)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 8000
                readTimeout = 12000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile) AppleWebKit/537.36")
                setRequestProperty("Referer", "https://translate.google.com/")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    Log.w(TAG, "TTS HTTP ${conn.responseCode} for lang=$langCode len=$chunkLen")
                    return@runCatching null
                }
                val contentType = conn.contentType?.lowercase().orEmpty()
                if (contentType.contains("text/html")) {
                    Log.w(TAG, "TTS returned HTML instead of audio for lang=$langCode")
                    return@runCatching null
                }
                val tmpFile = File(cacheDir, "$key.tmp")
                conn.inputStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (tmpFile.length() > 200L) {
                    if (target.exists()) target.delete()
                    if (!tmpFile.renameTo(target)) {
                        tmpFile.copyTo(target, overwrite = true)
                        tmpFile.delete()
                    }
                    target
                } else {
                    tmpFile.delete()
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.onFailure {
            Log.w(TAG, "TTS endpoint failed: ${it.message}")
        }.getOrNull()
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    private fun advanceOrStop(index: Int, isPlaylist: Boolean) {
        if (isPlaylist && index < playlist.lastIndex) {
            currentIdx = index + 1
            playAtIndex(currentIdx, true)
        } else {
            stop()
        }
    }

    private fun splitForTts(text: String, maxLen: Int): List<String> {
        if (text.length <= maxLen) return listOf(text)
        val result = mutableListOf<String>()
        var remaining = text.trim()
        while (remaining.length > maxLen) {
            val splitAt = remaining.lastIndexOf('.', maxLen).takeIf { it > maxLen / 3 }
                ?: remaining.lastIndexOf('،', maxLen).takeIf { it > maxLen / 3 }
                ?: remaining.lastIndexOf(',', maxLen).takeIf { it > maxLen / 3 }
                ?: remaining.lastIndexOf(' ', maxLen).takeIf { it > maxLen / 3 }
                ?: maxLen
            val piece = remaining.substring(0, (splitAt + 1).coerceAtMost(remaining.length)).trim()
            if (piece.isNotEmpty()) result.add(piece)
            remaining = remaining.substring((splitAt + 1).coerceAtMost(remaining.length)).trim()
        }
        if (remaining.isNotEmpty()) {
            result.add(remaining)
        }
        return result
    }

    private fun requestFocus(context: Context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(RawAudioHelper.buildMediaAttributes(AudioAttributes.CONTENT_TYPE_MUSIC))
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
            }
        }
    }

    private fun cancelTtsTimeout() {
        ttsTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        ttsTimeoutRunnable = null
    }

    private fun releaseMediaPlayerOnly() {
        val mp = mediaPlayer
        mediaPlayer = null
        RawAudioHelper.safeRelease(mp)
    }

    private fun stopTtsOnly() {
        activeUtteranceId = null
        pendingTtsAction = null
        runCatching { tts?.stop() }
    }

    fun stop() {
        playbackToken++
        cancelTtsTimeout()
        releaseMediaPlayerOnly()
        stopTtsOnly()
        ActiveAudioCoordinator.release(this)
        appContext?.let { ctx ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                audioFocusRequest?.let { runCatching { am?.abandonAudioFocusRequest(it) } }
                audioFocusRequest = null
            }
        }
        playlist = emptyList()
        currentIdx = 0
        _state.value = IbadahAudioState()
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
        ttsInitFailed = false
        runCatching { ioExecutor.shutdownNow() }
    }

    companion object {
        private const val TAG = "IbadahAudioManager"
    }
}
