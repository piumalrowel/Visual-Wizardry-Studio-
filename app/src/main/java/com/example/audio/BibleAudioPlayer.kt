package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.catalog.BibleBooksCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AudioPlayerState(
    val bookNumber: Int = 19,
    val chapter: Int = 23,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val isPrepared: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null
)

/**
 * Streams real public-domain KJV Audio Bible MP3 chapters from Wordproject
 * (https://www.wordproaudio.net/bibles/app/audio/1/{bookNumber}/{chapter}.mp3)
 * with seek, speed control, and chapter navigation.
 */
class BibleAudioPlayer(
    private val appContext: Context,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    fun audioUrlFor(bookNumber: Int, chapter: Int): String =
        "https://www.wordproaudio.net/bibles/app/audio/1/$bookNumber/$chapter.mp3"

    private fun isNetworkAvailable(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun selectAndPlay(bookNumber: Int, chapter: Int) {
        val safeBook = bookNumber.coerceIn(1, 66)
        val maxChap = BibleBooksCatalog.getBook(safeBook).chapterCount
        val safeChapter = chapter.coerceIn(1, maxChap)

        if (!isNetworkAvailable()) {
            _state.update {
                it.copy(
                    bookNumber = safeBook,
                    chapter = safeChapter,
                    isPlaying = false,
                    isPreparing = false,
                    isPrepared = false,
                    errorMessage = "Internet connection is required to stream Audio Bible."
                )
            }
            return
        }

        releasePlayer()
        _state.update {
            it.copy(
                bookNumber = safeBook,
                chapter = safeChapter,
                isPlaying = false,
                isPreparing = true,
                isPrepared = false,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        val url = audioUrlFor(safeBook, safeChapter)
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    applySpeed(player, _state.value.playbackSpeed)
                    player.start()
                    _state.update {
                        it.copy(
                            isPreparing = false,
                            isPrepared = true,
                            isPlaying = true,
                            durationMs = player.duration.coerceAtLeast(0),
                            errorMessage = null
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                    stopProgressTicker()
                }
                setOnErrorListener { _, what, extra ->
                    stopProgressTicker()
                    _state.update {
                        it.copy(
                            isPreparing = false,
                            isPrepared = false,
                            isPlaying = false,
                            errorMessage = "Unable to stream chapter audio ($what/$extra). Please check connection."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isPreparing = false,
                    isPrepared = false,
                    isPlaying = false,
                    errorMessage = e.localizedMessage ?: "Audio playback error"
                )
            }
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val mp = mediaPlayer
        if (mp == null || !current.isPrepared) {
            selectAndPlay(current.bookNumber, current.chapter)
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                stopProgressTicker()
                _state.update { it.copy(isPlaying = false) }
            } else {
                applySpeed(mp, current.playbackSpeed)
                mp.start()
                startProgressTicker()
                _state.update { it.copy(isPlaying = true) }
            }
        } catch (e: Exception) {
            _state.update { it.copy(errorMessage = e.localizedMessage ?: "Playback toggle failed") }
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        if (!_state.value.isPrepared) return
        val clamped = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
        try {
            mp.seekTo(clamped)
            _state.update { it.copy(positionMs = clamped) }
        } catch (_: Exception) {
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 2.0f)
        _state.update { it.copy(playbackSpeed = clamped) }
        val mp = mediaPlayer
        if (mp != null && _state.value.isPrepared) {
            applySpeed(mp, clamped)
        }
    }

    fun nextChapter() {
        val current = _state.value
        val book = BibleBooksCatalog.getBook(current.bookNumber)
        if (current.chapter < book.chapterCount) {
            selectAndPlay(current.bookNumber, current.chapter + 1)
        } else if (current.bookNumber < 66) {
            selectAndPlay(current.bookNumber + 1, 1)
        }
    }

    fun previousChapter() {
        val current = _state.value
        if (current.chapter > 1) {
            selectAndPlay(current.bookNumber, current.chapter - 1)
        } else if (current.bookNumber > 1) {
            val prevBook = BibleBooksCatalog.getBook(current.bookNumber - 1)
            selectAndPlay(prevBook.number, prevBook.chapterCount)
        }
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        try {
            val params: PlaybackParams = mp.playbackParams
            params.speed = speed
            mp.playbackParams = params
        } catch (_: Exception) {
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPrepared) {
                    try {
                        _state.update {
                            it.copy(
                                positionMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(it.durationMs),
                                isPlaying = mp.isPlaying
                            )
                        }
                    } catch (_: Exception) {
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    fun releasePlayer() {
        stopProgressTicker()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
