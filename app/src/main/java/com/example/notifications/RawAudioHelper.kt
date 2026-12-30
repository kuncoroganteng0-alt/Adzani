package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import androidx.annotation.RawRes
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicReference

/**
 * Lightweight app-wide coordinator so starting audio in any screen or preview
 * cleanly pauses/stops the previously active player instead of overlapping.
 */
object ActiveAudioCoordinator {
    private val activeStopper = AtomicReference<Pair<Any, () -> Unit>?>(null)

    fun claim(owner: Any, onStop: () -> Unit) {
        val prev = activeStopper.getAndSet(owner to onStop)
        if (prev != null && prev.first !== owner) {
            runCatching { prev.second.invoke() }
        }
    }

    fun release(owner: Any) {
        val cur = activeStopper.get()
        if (cur != null && cur.first === owner) {
            activeStopper.compareAndSet(cur, null)
        }
    }
}

/**
 * Shared rock-solid raw MP3/WAV player helper that tries three loading strategies:
 * 1) Direct AssetFileDescriptor (openRawResourceFd)
 * 2) Extracted local cache file (cacheDir/adzani_raw_cache/...)
 * 3) android.resource:// URI
 *
 * Uses USAGE_MEDIA + CONTENT_TYPE_MUSIC for widest device/emulator compatibility
 * and logs real errors instead of silently swallowing them.
 */
object RawAudioHelper {
    private const val TAG = "AdzaniAudio"
    private const val RAW_CACHE_DIR = "adzani_raw_cache"

    fun buildMediaAttributes(contentType: Int = AudioAttributes.CONTENT_TYPE_MUSIC): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(contentType)
            .build()

    fun isMediaVolumeMuted(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return runCatching { am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0 }.getOrDefault(false)
    }

    enum class LoadMethod {
        FD,
        CACHE_FILE,
        URI,
    }

    fun prepareAndStartRaw(
        context: Context,
        @RawRes rawResId: Int,
        contentType: Int = AudioAttributes.CONTENT_TYPE_MUSIC,
        onPreparedPlayer: (MediaPlayer) -> Unit,
        onCompletion: () -> Unit,
        onAllFailed: () -> Unit,
        isStillValid: () -> Boolean,
    ): Boolean {
        val methods = listOf(LoadMethod.FD, LoadMethod.CACHE_FILE, LoadMethod.URI)
        return tryNextMethod(
            context = context,
            rawResId = rawResId,
            methods = methods,
            methodIdx = 0,
            contentType = contentType,
            onPreparedPlayer = onPreparedPlayer,
            onCompletion = onCompletion,
            onAllFailed = onAllFailed,
            isStillValid = isStillValid,
        )
    }

    private fun tryNextMethod(
        context: Context,
        @RawRes rawResId: Int,
        methods: List<LoadMethod>,
        methodIdx: Int,
        contentType: Int,
        onPreparedPlayer: (MediaPlayer) -> Unit,
        onCompletion: () -> Unit,
        onAllFailed: () -> Unit,
        isStillValid: () -> Boolean,
    ): Boolean {
        if (!isStillValid()) return false
        if (methodIdx >= methods.size) {
            Log.e(TAG, "All raw load methods failed for resId=$rawResId")
            return false
        }

        val method = methods[methodIdx]
        val attrs = buildMediaAttributes(contentType)
        var mp: MediaPlayer? = null
        return try {
            val player = MediaPlayer()
            mp = player
            player.setAudioAttributes(attrs)
            player.setVolume(1.0f, 1.0f)

            when (method) {
                LoadMethod.FD -> {
                    val afd = context.resources.openRawResourceFd(rawResId)
                        ?: throw IllegalStateException("openRawResourceFd returned null for $rawResId")
                    try {
                        player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        player.prepare()
                    } finally {
                        runCatching { afd.close() }
                    }
                }

                LoadMethod.CACHE_FILE -> {
                    val file = extractRawToCache(context, rawResId)
                        ?: throw IllegalStateException("Failed to extract raw $rawResId to cache")
                    player.setDataSource(file.absolutePath)
                    player.prepare()
                }

                LoadMethod.URI -> {
                    val uri = Uri.parse("android.resource://${context.packageName}/$rawResId")
                    player.setDataSource(context, uri)
                    player.prepare()
                }
            }

            player.setOnCompletionListener {
                if (isStillValid()) onCompletion()
            }
            player.setOnErrorListener { failedPlayer, what, extra ->
                Log.e(TAG, "MediaPlayer error ($method) resId=$rawResId what=$what extra=$extra")
                safeRelease(failedPlayer)
                if (isStillValid()) {
                    val retryOk = tryNextMethod(
                        context = context,
                        rawResId = rawResId,
                        methods = methods,
                        methodIdx = methodIdx + 1,
                        contentType = contentType,
                        onPreparedPlayer = onPreparedPlayer,
                        onCompletion = onCompletion,
                        onAllFailed = onAllFailed,
                        isStillValid = isStillValid,
                    )
                    if (!retryOk && isStillValid()) {
                        onAllFailed()
                    }
                }
                true
            }

            if (!isStillValid()) {
                safeRelease(player)
                return false
            }

            player.setVolume(1.0f, 1.0f)
            player.start()
            onPreparedPlayer(player)
            true
        } catch (t: Throwable) {
            Log.e(TAG, "Failed raw load ($method) resId=$rawResId: ${t.message}")
            safeRelease(mp)
            tryNextMethod(
                context = context,
                rawResId = rawResId,
                methods = methods,
                methodIdx = methodIdx + 1,
                contentType = contentType,
                onPreparedPlayer = onPreparedPlayer,
                onCompletion = onCompletion,
                onAllFailed = onAllFailed,
                isStillValid = isStillValid,
            )
        }
    }

    fun extractRawToCache(context: Context, @RawRes rawResId: Int): File? {
        return runCatching {
            val dir = File(context.cacheDir, RAW_CACHE_DIR).apply { mkdirs() }
            val entryName = runCatching { context.resources.getResourceEntryName(rawResId) }
                .getOrDefault("res_$rawResId")
            val ext = if (entryName.startsWith("nada_")) "wav" else "mp3"
            val target = File(dir, "${entryName}_$rawResId.$ext")
            if (target.exists() && target.length() > 256L) {
                return@runCatching target
            }
            val tmp = File(dir, "${entryName}_$rawResId.tmp")
            context.resources.openRawResource(rawResId).use { input ->
                FileOutputStream(tmp).use { output ->
                    input.copyTo(output)
                }
            }
            if (tmp.length() > 256L) {
                if (target.exists()) target.delete()
                if (!tmp.renameTo(target)) {
                    tmp.copyTo(target, overwrite = true)
                    tmp.delete()
                }
                target
            } else {
                tmp.delete()
                null
            }
        }.onFailure {
            Log.e(TAG, "extractRawToCache failed for $rawResId: ${it.message}")
        }.getOrNull()
    }

    fun safeRelease(player: MediaPlayer?) {
        if (player == null) return
        runCatching { player.setOnPreparedListener(null) }
        runCatching { player.setOnCompletionListener(null) }
        runCatching { player.setOnErrorListener(null) }
        runCatching { if (player.isPlaying) player.stop() }
        runCatching { player.release() }
    }
}
