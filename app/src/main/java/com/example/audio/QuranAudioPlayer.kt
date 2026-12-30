package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.notifications.ActiveAudioCoordinator
import com.example.notifications.RawAudioHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors

data class AudioPlaybackState(
    val activeUrl: String? = null,
    val activeLabel: String = "",
    val activeAyahNumber: Int? = null,
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val error: String? = null,
)

class QuranAudioPlayer {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private var mediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var appContext: Context? = null
    private var playbackToken: Long = 0L
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun togglePlay(
        context: Context,
        url: String,
        label: String,
        ayahNumber: Int? = null,
        onCompleted: (() -> Unit)? = null,
    ) {
        appContext = context.applicationContext
        if (url.isBlank()) {
            _state.value = AudioPlaybackState(error = "Audio murottal belum tersedia.")
            return
        }
        val current = _state.value
        if (current.activeUrl == url && (current.isPlaying || current.isPreparing)) {
            stop()
            return
        }

        playInternal(url, label, ayahNumber, onCompleted)
    }

    fun playForced(
        context: Context,
        url: String,
        label: String,
        ayahNumber: Int? = null,
        onCompleted: (() -> Unit)? = null,
    ) {
        appContext = context.applicationContext
        if (url.isBlank()) {
            _state.value = AudioPlaybackState(error = "Audio murottal belum tersedia.")
            return
        }
        playInternal(url, label, ayahNumber, onCompleted)
    }

    private fun playInternal(
        url: String,
        label: String,
        ayahNumber: Int?,
        onCompleted: (() -> Unit)?,
    ) {
        val ctx = appContext ?: return
        ActiveAudioCoordinator.claim(this) { mainHandler.post { stop() } }
        val token = ++playbackToken
        releasePlayer()
        requestAudioFocus(ctx)
        _state.value = AudioPlaybackState(
            activeUrl = url,
            activeLabel = label,
            activeAyahNumber = ayahNumber,
            isPreparing = true,
        )

        // Download to local cache first so MediaPlayer avoids HTTPS redirect/TLS/chunked bugs
        // on Android emulators and plays instantly on repeat.
        ioExecutor.execute {
            val cached = downloadOrGetCachedMp3(ctx, url)
            mainHandler.post {
                if (token != playbackToken) return@post
                if (cached != null && cached.exists() && cached.length() > 1024L) {
                    val ok = playFromFile(cached, url, label, ayahNumber, token, onCompleted)
                    if (ok) return@post
                    // Delete corrupt cached file and fall back to streaming
                    runCatching { cached.delete() }
                }
                playDirectStream(ctx, url, label, ayahNumber, token, onCompleted)
            }
        }
    }

    private fun playFromFile(
        file: File,
        url: String,
        label: String,
        ayahNumber: Int?,
        token: Long,
        onCompleted: (() -> Unit)?,
    ): Boolean {
        return runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(RawAudioHelper.buildMediaAttributes(AudioAttributes.CONTENT_TYPE_MUSIC))
                setVolume(1.0f, 1.0f)
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    mainHandler.post {
                        if (token != playbackToken) return@post
                        if (onCompleted != null) onCompleted() else stop()
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "playFromFile error what=$what extra=$extra file=${file.name}")
                    mainHandler.post {
                        if (token == playbackToken) {
                            runCatching { file.delete() }
                            appContext?.let { ctx ->
                                playDirectStream(ctx, url, label, ayahNumber, token, onCompleted)
                            } ?: stopWithError("Gagal memutar audio murottal.")
                        }
                    }
                    true
                }
                prepare()
                setVolume(1.0f, 1.0f)
                start()
            }
            mediaPlayer = mp
            _state.value = AudioPlaybackState(
                activeUrl = url,
                activeLabel = label,
                activeAyahNumber = ayahNumber,
                isPreparing = false,
                isPlaying = true,
            )
            true
        }.onFailure {
            Log.e(TAG, "playFromFile exception: ${it.message}")
        }.getOrDefault(false)
    }

    private fun playDirectStream(
        ctx: Context,
        url: String,
        label: String,
        ayahNumber: Int?,
        token: Long,
        onCompleted: (() -> Unit)?,
    ) {
        if (token != playbackToken) return
        releasePlayer()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(RawAudioHelper.buildMediaAttributes(AudioAttributes.CONTENT_TYPE_MUSIC))
                setVolume(1.0f, 1.0f)
                setDataSource(ctx, Uri.parse(url))
                setOnPreparedListener { player ->
                    mainHandler.post {
                        if (token != playbackToken) {
                            RawAudioHelper.safeRelease(player)
                            return@post
                        }
                        player.setVolume(1.0f, 1.0f)
                        player.start()
                        _state.value = AudioPlaybackState(
                            activeUrl = url,
                            activeLabel = label,
                            activeAyahNumber = ayahNumber,
                            isPreparing = false,
                            isPlaying = true,
                        )
                    }
                }
                setOnCompletionListener {
                    mainHandler.post {
                        if (token != playbackToken) return@post
                        if (onCompleted != null) onCompleted() else stop()
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "playDirectStream error what=$what extra=$extra url=$url")
                    mainHandler.post {
                        if (token == playbackToken) {
                            stopWithError("Gagal memutar audio murottal. Pastikan koneksi internet aktif.")
                        }
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (t: Throwable) {
            Log.e(TAG, "playDirectStream exception: ${t.message}")
            stopWithError("Tidak dapat memutar audio saat ini.")
        }
    }

    private fun downloadOrGetCachedMp3(ctx: Context, urlString: String): File? {
        return runCatching {
            val dir = File(ctx.cacheDir, QURAN_CACHE_DIR).apply { mkdirs() }
            val key = sha256(urlString)
            val target = File(dir, "$key.mp3")
            if (target.exists() && target.length() > 1024L) {
                return@runCatching target
            }

            var currentUrl = urlString
            var redirects = 0
            while (redirects < 5) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 10_000
                    readTimeout = 20_000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile) AppleWebKit/537.36")
                }
                try {
                    val code = conn.responseCode
                    if (code in 300..399) {
                        val loc = conn.getHeaderField("Location") ?: return@runCatching null
                        currentUrl = URL(URL(currentUrl), loc).toString()
                        redirects++
                        continue
                    }
                    if (code !in 200..299) {
                        Log.e(TAG, "Quran audio HTTP $code for $currentUrl")
                        return@runCatching null
                    }
                    val contentType = conn.contentType?.lowercase().orEmpty()
                    if (contentType.contains("text/html")) {
                        Log.e(TAG, "Quran audio returned HTML instead of MP3 for $currentUrl")
                        return@runCatching null
                    }
                    val tmp = File(dir, "$key.tmp")
                    conn.inputStream.use { input ->
                        FileOutputStream(tmp).use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (tmp.length() > 1024L) {
                        if (target.exists()) target.delete()
                        if (!tmp.renameTo(target)) {
                            tmp.copyTo(target, overwrite = true)
                            tmp.delete()
                        }
                        return@runCatching target
                    } else {
                        tmp.delete()
                        return@runCatching null
                    }
                } finally {
                    conn.disconnect()
                }
            }
            null
        }.onFailure {
            Log.e(TAG, "downloadOrGetCachedMp3 failed for $urlString: ${it.message}")
        }.getOrNull()
    }

    private fun stopWithError(message: String) {
        abandonAudioFocus()
        releasePlayer()
        ActiveAudioCoordinator.release(this)
        _state.value = AudioPlaybackState(error = message)
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    fun stop() {
        playbackToken++
        releasePlayer()
        abandonAudioFocus()
        ActiveAudioCoordinator.release(this)
        _state.value = AudioPlaybackState()
    }

    fun release() {
        stop()
        runCatching { ioExecutor.shutdownNow() }
        appContext = null
    }

    private fun requestAudioFocus(context: Context?) {
        val ctx = context ?: return
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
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

    private fun abandonAudioFocus() {
        val ctx = appContext ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioFocusRequest?.let { runCatching { am?.abandonAudioFocusRequest(it) } }
            audioFocusRequest = null
        }
    }

    private fun releasePlayer() {
        val mp = mediaPlayer
        mediaPlayer = null
        RawAudioHelper.safeRelease(mp)
    }

    companion object {
        private const val TAG = "QuranAudioPlayer"
        private const val QURAN_CACHE_DIR = "adzani_quran_cache"
    }
}
