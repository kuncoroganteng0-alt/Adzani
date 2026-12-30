package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.RawRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DzikirAudioTrack(
    val id: String,
    val title: String,
    @RawRes val rawResId: Int,
)

data class DzikirAudioState(
    val currentTrackId: String? = null,
    val currentTitle: String? = null,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isPlaylistMode: Boolean = false,
    val currentIndex: Int = 0,
    val totalTracks: Int = 0,
) {
    val isActive: Boolean get() = currentTrackId != null
}

class DzikirAudioPlayer {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaPlayer: android.media.MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var playlist: List<DzikirAudioTrack> = emptyList()
    private var currentIdx: Int = 0
    private var appContext: Context? = null
    private var playbackToken: Long = 0L

    private val _state = MutableStateFlow(DzikirAudioState())
    val state: StateFlow<DzikirAudioState> = _state.asStateFlow()

    fun toggleSingle(
        context: Context,
        track: DzikirAudioTrack,
        onError: (() -> Unit)? = null,
    ) {
        val current = _state.value
        if (current.currentTrackId == track.id && !current.isPlaylistMode) {
            togglePauseResume()
            return
        }
        appContext = context.applicationContext
        playlist = listOf(track)
        currentIdx = 0
        playAtIndex(index = 0, isPlaylist = false, onError = onError)
    }

    fun startPlaylist(
        context: Context,
        tracks: List<DzikirAudioTrack>,
        startIndex: Int = 0,
        onError: (() -> Unit)? = null,
    ) {
        if (tracks.isEmpty()) return
        appContext = context.applicationContext
        playlist = tracks
        currentIdx = startIndex.coerceIn(0, tracks.lastIndex)
        playAtIndex(index = currentIdx, isPlaylist = true, onError = onError)
    }

    fun togglePauseResume() {
        val cur = _state.value
        val mp = mediaPlayer ?: run {
            if (cur.isActive) playAtIndex(currentIdx, cur.isPlaylistMode)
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
            if (cur.isActive) playAtIndex(currentIdx, cur.isPlaylistMode)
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
        onError: (() -> Unit)? = null,
    ) {
        val ctx = appContext ?: return
        val track = playlist.getOrNull(index) ?: run {
            stop()
            return
        }
        ActiveAudioCoordinator.claim(this) { mainHandler.post { stop() } }
        val token = ++playbackToken
        releasePlayerOnly()
        requestFocus(ctx)

        if (RawAudioHelper.isMediaVolumeMuted(ctx)) {
            Log.w(TAG, "Device STREAM_MUSIC volume is 0 when playing '${track.title}'")
        }

        val started = RawAudioHelper.prepareAndStartRaw(
            context = ctx,
            rawResId = track.rawResId,
            contentType = AudioAttributes.CONTENT_TYPE_MUSIC,
            onPreparedPlayer = { player ->
                mediaPlayer = player
            },
            onCompletion = {
                mainHandler.post {
                    if (token != playbackToken) return@post
                    if (isPlaylist && index < playlist.lastIndex) {
                        currentIdx = index + 1
                        playAtIndex(currentIdx, true, onError)
                    } else {
                        stop()
                    }
                }
            },
            onAllFailed = {
                mainHandler.post {
                    if (token == playbackToken) {
                        stop()
                        onError?.invoke()
                    }
                }
            },
            isStillValid = { token == playbackToken },
        )

        if (started) {
            _state.value = DzikirAudioState(
                currentTrackId = track.id,
                currentTitle = track.title,
                isPlaying = true,
                isPaused = false,
                isPlaylistMode = isPlaylist,
                currentIndex = index,
                totalTracks = playlist.size,
            )
        } else {
            stop()
            onError?.invoke()
        }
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

    private fun releasePlayerOnly() {
        val mp = mediaPlayer
        mediaPlayer = null
        RawAudioHelper.safeRelease(mp)
    }

    fun stop() {
        playbackToken++
        releasePlayerOnly()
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
        _state.value = DzikirAudioState()
    }

    fun release() {
        stop()
        appContext = null
    }

    companion object {
        private const val TAG = "DzikirAudioPlayer"
    }
}
