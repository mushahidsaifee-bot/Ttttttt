package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AdhanPlayerState(
    val selectedTrackIndex: Int = 0,
    val isPlaying: Boolean = false,
    val volume: Float = 0.85f,
    val progressFraction: Float = 0f,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0
)

class AdhanPlayerController(
    private val appContext: Context,
    private val scope: CoroutineScope
) {
    private val rawTracks = listOf(
        R.raw.adhan_1,
        R.raw.adhan_2,
        R.raw.adhan_3,
        R.raw.adhan_4,
        R.raw.adhan_5
    )

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AdhanPlayerState())
    val state: StateFlow<AdhanPlayerState> = _state.asStateFlow()

    fun selectTrack(index: Int, autoPlay: Boolean = false) {
        val safeIdx = index.coerceIn(0, rawTracks.lastIndex)
        val wasPlaying = _state.value.isPlaying
        stopAndReleasePlayer()
        _state.update {
            it.copy(
                selectedTrackIndex = safeIdx,
                isPlaying = false,
                progressFraction = 0f,
                currentPositionMs = 0,
                durationMs = 0
            )
        }
        if (autoPlay || wasPlaying) {
            play()
        }
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        val existing = mediaPlayer
        if (existing != null) {
            runCatching {
                existing.setVolume(_state.value.volume, _state.value.volume)
                existing.start()
                _state.update { it.copy(isPlaying = true) }
                startProgressUpdates()
            }.onFailure {
                stopAndReleasePlayer()
            }
            return
        }

        val resId = rawTracks.getOrElse(_state.value.selectedTrackIndex) { R.raw.adhan_1 }
        val player = MediaPlayer.create(appContext, resId)?.apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setVolume(_state.value.volume, _state.value.volume)
            setOnCompletionListener {
                progressJob?.cancel()
                _state.update {
                    it.copy(
                        isPlaying = false,
                        progressFraction = 0f,
                        currentPositionMs = 0
                    )
                }
                stopAndReleasePlayer()
            }
        } ?: return

        mediaPlayer = player
        runCatching {
            val dur = player.duration.coerceAtLeast(1)
            player.start()
            _state.update {
                it.copy(
                    isPlaying = true,
                    durationMs = dur,
                    currentPositionMs = 0,
                    progressFraction = 0f
                )
            }
            startProgressUpdates()
        }.onFailure {
            stopAndReleasePlayer()
        }
    }

    fun pause() {
        progressJob?.cancel()
        runCatching {
            mediaPlayer?.takeIf { it.isPlaying }?.pause()
        }
        _state.update { it.copy(isPlaying = false) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        runCatching {
            mediaPlayer?.setVolume(clamped, clamped)
        }
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer ?: break
                val playing = runCatching { player.isPlaying }.getOrDefault(false)
                if (!playing) break
                val pos = runCatching { player.currentPosition }.getOrDefault(0)
                val dur = runCatching { player.duration }.getOrDefault(1).coerceAtLeast(1)
                _state.update {
                    it.copy(
                        currentPositionMs = pos,
                        durationMs = dur,
                        progressFraction = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                    )
                }
                delay(200L)
            }
        }
    }

    fun stopAndReleasePlayer() {
        progressJob?.cancel()
        progressJob = null
        runCatching {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        }
        mediaPlayer = null
        _state.update { it.copy(isPlaying = false) }
    }
}
