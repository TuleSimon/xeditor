package com.tule.xeditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Represents the current export/processing state.
 */
sealed class XEditorExportState {
    data object Idle : XEditorExportState()
    data class Processing(val progress: Float) : XEditorExportState()
    data class Success(val outputPath: String) : XEditorExportState()
    data class Error(val message: String, val cause: Throwable? = null) : XEditorExportState()
}

/**
 * Holds all mutable state for an [XEditor] instance.
 * Create via [rememberXEditorState].
 */
class XEditorState internal constructor(
    val player: ExoPlayer,
    val config: XEditorConfig,
) {
    private val _trimStartMs = MutableStateFlow(0L)
    val trimStartMs: StateFlow<Long> = _trimStartMs.asStateFlow()

    private val _trimEndMs = MutableStateFlow(0L)
    val trimEndMs: StateFlow<Long> = _trimEndMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _exportState = MutableStateFlow<XEditorExportState>(XEditorExportState.Idle)
    val exportState: StateFlow<XEditorExportState> = _exportState.asStateFlow()

    var mediaUri: String? = null
        private set

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) {
                val duration = player.duration.coerceAtLeast(0L)
                _durationMs.value = duration
                if (_trimEndMs.value == 0L) {
                    _trimEndMs.value = duration
                }
            }
        }
    }

    init {
        player.addListener(playerListener)
    }

    /** Load a media file by URI string (file path or content URI). */
    fun setMedia(uri: String) {
        mediaUri = uri
        _trimStartMs.value = 0L
        _trimEndMs.value = 0L
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
    }

    /** Set the trim start position. Clamped to [0, trimEnd]. */
    fun setTrimStart(positionMs: Long) {
        _trimStartMs.value = positionMs.coerceIn(0L, _trimEndMs.value)
    }

    /** Set the trim end position. Clamped to [trimStart, duration]. */
    fun setTrimEnd(positionMs: Long) {
        _trimEndMs.value = positionMs.coerceIn(_trimStartMs.value, _durationMs.value)
    }

    fun play() {
        player.playWhenReady = true
    }

    fun pause() {
        player.playWhenReady = false
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
    }

    /** Trim duration in milliseconds. */
    val trimDurationMs: Long
        get() = _trimEndMs.value - _trimStartMs.value

    internal fun release() {
        player.removeListener(playerListener)
        player.release()
    }
}

/**
 * Creates and remembers an [XEditorState] bound to the current composition lifecycle.
 * The underlying [ExoPlayer] is automatically released when the composition leaves.
 *
 * @param config Editor configuration.
 */
@Composable
fun rememberXEditorState(
    config: XEditorConfig = XEditorConfig.Default,
): XEditorState {
    val context = LocalContext.current
    val state = remember(config) {
        val player = ExoPlayer.Builder(context).build()
        XEditorState(player = player, config = config)
    }
    DisposableEffect(state) {
        onDispose { state.release() }
    }
    return state
}
