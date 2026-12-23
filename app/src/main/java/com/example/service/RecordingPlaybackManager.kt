package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import com.example.data.model.CallRecording
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val activeRecording: CallRecording? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val speed: Float = 1.0f,
    val errorMessage: String? = null
)

class RecordingPlaybackManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun togglePlayPause(recording: CallRecording) {
        val current = _state.value
        if (current.activeRecording?.id == recording.id && mediaPlayer != null) {
            if (current.isPlaying) {
                pause()
            } else {
                resume()
            }
            return
        }
        startPlayback(recording)
    }

    fun startPlayback(recording: CallRecording) {
        stopInternal()
        val uri = Uri.parse(recording.contentUri)
        val result = runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(context, uri)
                prepare()
                setOnCompletionListener {
                    progressJob?.cancel()
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        currentPositionMs = 0L
                    )
                    runCatching { seekTo(0) }
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        errorMessage = "خطا در پخش فایل صوتی"
                    )
                    true
                }
                start()
            }
            mediaPlayer = player
            val speed = _state.value.speed
            applySpeed(player, speed)
            _state.value = PlaybackState(
                activeRecording = recording,
                isPlaying = true,
                currentPositionMs = 0L,
                durationMs = player.duration.toLong().coerceAtLeast(recording.durationMillis),
                speed = speed,
                errorMessage = null
            )
            startProgressTicker()
        }

        result.onFailure {
            _state.value = PlaybackState(
                activeRecording = recording,
                isPlaying = false,
                errorMessage = "فایل صوتی یافت نشد یا قابل پخش نیست"
            )
        }
    }

    fun pause() {
        runCatching { mediaPlayer?.pause() }
        progressJob?.cancel()
        _state.value = _state.value.copy(isPlaying = false)
    }

    fun resume() {
        val player = mediaPlayer ?: return
        runCatching {
            player.start()
            _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
            startProgressTicker()
        }
    }

    fun seekTo(positionMs: Long) {
        val player = mediaPlayer ?: return
        val max = _state.value.durationMs.coerceAtLeast(0L)
        val target = positionMs.coerceIn(0L, max)
        runCatching { player.seekTo(target.toInt()) }
        _state.value = _state.value.copy(currentPositionMs = target)
    }

    fun skipBy(deltaMs: Long) {
        seekTo(_state.value.currentPositionMs + deltaMs)
    }

    fun cycleSpeed() {
        val options = listOf(1.0f, 1.25f, 1.5f, 2.0f, 0.75f)
        val currentIdx = options.indexOf(_state.value.speed).coerceAtLeast(0)
        val nextSpeed = options[(currentIdx + 1) % options.size]
        setSpeed(nextSpeed)
    }

    fun setSpeed(speed: Float) {
        _state.value = _state.value.copy(speed = speed)
        mediaPlayer?.let { applySpeed(it, speed) }
    }

    fun stop() {
        stopInternal()
        _state.value = PlaybackState()
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = player.playbackParams
                params.speed = speed
                player.playbackParams = params
            }
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && mediaPlayer != null && _state.value.isPlaying) {
                val pos = runCatching { mediaPlayer?.currentPosition?.toLong() ?: 0L }.getOrDefault(0L)
                _state.value = _state.value.copy(currentPositionMs = pos)
                delay(150L)
            }
        }
    }

    private fun stopInternal() {
        progressJob?.cancel()
        val player = mediaPlayer
        mediaPlayer = null
        if (player != null) {
            runCatching { player.stop() }
            runCatching { player.release() }
        }
    }
}
