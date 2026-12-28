package com.plenumnation.wala.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.plenumnation.wala.model.MediaItem
import com.plenumnation.wala.model.RepeatModeState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

data class MusicPlaybackState(
    val currentSong: MediaItem? = null,
    val queue: List<MediaItem> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeState = RepeatModeState.OFF,
    val errorMessage: String? = null
)

class PlenumMusicController(
    context: Context,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext
    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(appContext).build()

    private val _state = MutableStateFlow(MusicPlaybackState())
    val state: StateFlow<MusicPlaybackState> = _state.asStateFlow()

    private var tickerJob: Job? = null

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
                if (isPlaying) startTicker() else stopTicker()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val dur = exoPlayer.duration.coerceAtLeast(0L)
                    _state.value = _state.value.copy(durationMs = dur, errorMessage = null)
                } else if (playbackState == Player.STATE_ENDED) {
                    handleTrackEnded()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val active = _state.value.currentSong
                if (active != null && !active.streamUrl.startsWith("synth://")) {
                    // Fallback to synthesized local audio preview if stream host is unreachable offline
                    playInternal(active, _state.value.queue, forceSynth = true)
                } else {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        errorMessage = error.message ?: "Unable to play audio track"
                    )
                }
            }
        })
    }

    fun primeDefaultSong(songs: List<MediaItem>) {
        if (_state.value.currentSong != null || songs.isEmpty()) return
        _state.value = _state.value.copy(
            currentSong = songs.first(),
            queue = songs,
            durationMs = songs.first().durationSeconds * 1000L
        )
    }

    fun playSong(song: MediaItem, queue: List<MediaItem>) {
        playInternal(song, queue, forceSynth = false)
    }

    private fun playInternal(song: MediaItem, queue: List<MediaItem>, forceSynth: Boolean) {
        val resolvedUri = if (forceSynth || song.streamUrl.isBlank() || song.streamUrl.startsWith("synth://")) {
            val wavFile = ensureSynthWavFile(song)
            Uri.fromFile(wavFile)
        } else {
            Uri.parse(song.streamUrl)
        }

        _state.value = _state.value.copy(
            currentSong = song,
            queue = queue.ifEmpty { listOf(song) },
            positionMs = 0L,
            durationMs = (song.durationSeconds * 1000L).coerceAtLeast(18_000L),
            errorMessage = null
        )

        exoPlayer.setMediaItem(ExoMediaItem.fromUri(resolvedUri))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun togglePlayPause() {
        val current = _state.value.currentSong ?: return
        if (exoPlayer.mediaItemCount == 0) {
            playSong(current, _state.value.queue)
            return
        }
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                exoPlayer.seekTo(0L)
            }
            exoPlayer.play()
        }
    }

    fun pause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(1L))
        exoPlayer.seekTo(clamped)
        _state.value = _state.value.copy(positionMs = clamped)
    }

    fun nextTrack() {
        val q = _state.value.queue
        val current = _state.value.currentSong ?: return
        if (q.isEmpty()) return
        val next = if (_state.value.shuffleEnabled && q.size > 1) {
            q.filter { it.id != current.id }.randomOrNull() ?: q.first()
        } else {
            val idx = q.indexOfFirst { it.id == current.id }
            val nextIdx = if (idx < 0 || idx + 1 >= q.size) 0 else idx + 1
            q[nextIdx]
        }
        playSong(next, q)
    }

    fun previousTrack() {
        if (exoPlayer.currentPosition > 3500L) {
            seekTo(0L)
            return
        }
        val q = _state.value.queue
        val current = _state.value.currentSong ?: return
        if (q.isEmpty()) return
        val idx = q.indexOfFirst { it.id == current.id }
        val prevIdx = if (idx <= 0) q.lastIndex else idx - 1
        playSong(q[prevIdx], q)
    }

    fun toggleShuffle() {
        _state.value = _state.value.copy(shuffleEnabled = !_state.value.shuffleEnabled)
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatModeState.OFF -> RepeatModeState.ALL
            RepeatModeState.ALL -> RepeatModeState.ONE
            RepeatModeState.ONE -> RepeatModeState.OFF
        }
        _state.value = _state.value.copy(repeatMode = next)
    }

    private fun handleTrackEnded() {
        when (_state.value.repeatMode) {
            RepeatModeState.ONE -> {
                exoPlayer.seekTo(0L)
                exoPlayer.play()
            }
            RepeatModeState.ALL -> nextTrack()
            RepeatModeState.OFF -> {
                val q = _state.value.queue
                val current = _state.value.currentSong
                val idx = q.indexOfFirst { it.id == current?.id }
                if (idx >= 0 && idx + 1 < q.size) {
                    nextTrack()
                } else {
                    _state.value = _state.value.copy(isPlaying = false, positionMs = 0L)
                }
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch(Dispatchers.Main) {
            while (isActive && exoPlayer.isPlaying) {
                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration.takeIf { it > 0L } ?: _state.value.durationMs
                _state.value = _state.value.copy(positionMs = pos, durationMs = dur)
                delay(350L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
    }

    private fun ensureSynthWavFile(song: MediaItem): File {
        val dir = File(appContext.cacheDir, "plenum_audio")
        if (!dir.exists()) dir.mkdirs()
        val safeName = song.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(dir, "$safeName.wav")
        if (file.exists() && file.length() > 1024L) return file

        val sampleRate = 22050
        val seconds = 20
        val numSamples = sampleRate * seconds
        val seedOffset = kotlin.math.abs(song.id.hashCode() % 5)
        val chordRoots = listOf(220.0, 261.63, 196.0, 174.61, 246.94)
        val baseFreq = chordRoots[seedOffset]
        val pcmData = ByteArray(numSamples * 2)
        val buffer = ByteBuffer.wrap(pcmData).order(ByteOrder.LITTLE_ENDIAN)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val section = ((t / 2.5).toInt()) % 4
            val root = when (section) {
                0 -> baseFreq
                1 -> baseFreq * 1.12246
                2 -> baseFreq * 1.33484
                else -> baseFreq * 1.49831
            }
            val third = root * 1.25992
            val fifth = root * 1.49831
            val beatEnv = 0.45 + 0.55 * kotlin.math.exp(-((t % 0.625) * 4.5))
            val wave = (
                0.48 * sin(2.0 * PI * root * t) +
                    0.28 * sin(2.0 * PI * third * t) +
                    0.24 * sin(2.0 * PI * fifth * t)
                ) * beatEnv * 0.28
            val sample = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer.putShort(sample.toShort())
        }

        FileOutputStream(file).use { out ->
            val totalDataLen = pcmData.size + 36
            val byteRate = sampleRate * 2
            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("RIFF".toByteArray())
                putInt(totalDataLen)
                put("WAVE".toByteArray())
                put("fmt ".toByteArray())
                putInt(16)
                putShort(1.toShort())
                putShort(1.toShort())
                putInt(sampleRate)
                putInt(byteRate)
                putShort(2.toShort())
                putShort(16.toShort())
                put("data".toByteArray())
                putInt(pcmData.size)
            }.array()
            out.write(header)
            out.write(pcmData)
        }
        return file
    }

    fun release() {
        stopTicker()
        exoPlayer.release()
    }
}

object YoutubeUrlHelper {
    private val patterns = listOf(
        Regex("(?:v=|/v/|youtu\\.be/|/embed/|/shorts/)([A-Za-z0-9_-]{11})"),
        Regex("^([A-Za-z0-9_-]{11})$")
    )

    fun extractVideoId(input: String): String {
        val trimmed = input.trim()
        for (regex in patterns) {
            val match = regex.find(trimmed)
            if (match != null) {
                return match.groupValues[1]
            }
        }
        return ""
    }

    fun watchUrl(videoId: String): String = "https://www.youtube.com/watch?v=$videoId"

    fun embedHtml(videoId: String): String = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          html, body { margin:0; padding:0; width:100%; height:100%; background:#000000; overflow:hidden; }
          iframe { width:100%; height:100%; border:0; }
        </style>
        </head>
        <body>
          <iframe
            src="https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1"
            allow="autoplay; encrypted-media; fullscreen; picture-in-picture"
            allowfullscreen>
          </iframe>
        </body>
        </html>
    """.trimIndent()
}
