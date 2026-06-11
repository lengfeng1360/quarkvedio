package com.somebody.quarkvedio.ui.screen.player

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.session.MediaSession
import com.somebody.quarkvedio.data.local.UserPreferences
import com.somebody.quarkvedio.domain.usecase.library.GetDownloadUrlUseCase
import com.somebody.quarkvedio.ui.state.PlayerUiState
import com.somebody.quarkvedio.ui.state.SubtitleTrackInfo
import com.somebody.quarkvedio.util.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val getDownloadUrlUseCase: GetDownloadUrlUseCase,
    private val userPreferences: UserPreferences,
    private val application: Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var player: Player? = null
    private var filePath: String = ""
    private var mediaSession: MediaSession? = null

    fun initializePlayer(exoPlayer: Player, filePath: String, title: String) {
        this.player = exoPlayer
        this.filePath = filePath

        _uiState.update {
            it.copy(title = title, isLoading = true)
        }

        setupPlayerListeners(exoPlayer)
        loadDownloadUrl(filePath)
    }

    private fun setupPlayerListeners(exoPlayer: Player) {
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _uiState.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        _uiState.update {
                            it.copy(isLoading = false, duration = exoPlayer.duration)
                        }
                    }
                    Player.STATE_BUFFERING -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    Player.STATE_ENDED -> {
                        _uiState.update { it.copy(isPlaying = false) }
                        // 播放结束，重置进度
                        viewModelScope.launch {
                            userPreferences.savePlaybackPosition(filePath, 0L)
                        }
                    }
                    Player.STATE_IDLE -> {}
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val subtitleTracks = mutableListOf<SubtitleTrackInfo>()
                var trackIndex = 0
                for (group in tracks.groups) {
                    if (group.type == C.TRACK_TYPE_TEXT) {
                        for (i in 0 until group.length) {
                            val format = group.getTrackFormat(i)
                            subtitleTracks.add(
                                SubtitleTrackInfo(
                                    index = trackIndex,
                                    language = format.language,
                                    label = format.label,
                                    mimeType = format.sampleMimeType
                                )
                            )
                            trackIndex++
                        }
                    }
                }
                _uiState.update { it.copy(subtitleTracks = subtitleTracks) }
            }
        })
    }

    private fun loadDownloadUrl(path: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = getDownloadUrlUseCase(path)) {
                is NetworkResult.Success -> {
                    player?.apply {
                        setMediaItem(MediaItem.fromUri(result.data))
                        playWhenReady = true
                        prepare()
                    }
                    // 创建 MediaSession
                    mediaSession?.release()
                    mediaSession = player?.let {
                        MediaSession.Builder(application, it).build()
                    }
                    // 恢复播放进度
                    val savedPosition = userPreferences.getPlaybackPosition(path)
                    if (savedPosition > 0) {
                        player?.seekTo(savedPosition)
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    fun togglePlayPause() {
        player?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    fun seekTo(position: Long) {
        player?.seekTo(position)
    }

    fun setPlaybackSpeed(speed: Float) {
        player?.setPlaybackSpeed(speed)
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun setFullscreen(fullscreen: Boolean) {
        _uiState.update { it.copy(isFullscreen = fullscreen) }
    }

    fun setPipMode(inPipMode: Boolean) {
        _uiState.update { it.copy(isInPipMode = inPipMode) }
    }

    fun selectSubtitle(index: Int) {
        player?.let { exoPlayer ->
            _uiState.update { it.copy(selectedSubtitleIndex = index) }
            val params = exoPlayer.trackSelectionParameters.buildUpon()
            if (index < 0) {
                // 关闭字幕
                params.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            } else {
                params.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                // 选择指定轨道
                val subtitleTracks = _uiState.value.subtitleTracks
                if (index < subtitleTracks.size) {
                    // 简单实现：启用文本轨道
                }
            }
            exoPlayer.trackSelectionParameters = params.build()
        }
    }

    fun saveCurrentPosition() {
        val pos = player?.currentPosition ?: return
        if (filePath.isNotEmpty()) {
            viewModelScope.launch {
                userPreferences.savePlaybackPosition(filePath, pos)
            }
        }
    }

    fun releasePlayer() {
        saveCurrentPosition()
        mediaSession?.release()
        mediaSession = null
        player?.stop()
        player = null
        _uiState.update { PlayerUiState() }
    }

    fun getCurrentPosition(): Long = player?.currentPosition ?: 0L

    fun formatTime(millis: Long): String {
        if (millis < 0) return "00:00"
        val seconds = (millis / 1000) % 60
        val minutes = (millis / (1000 * 60)) % 60
        val hours = millis / (1000 * 60 * 60)
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }
}
