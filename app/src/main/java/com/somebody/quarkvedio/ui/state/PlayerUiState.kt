package com.somebody.quarkvedio.ui.state

/**
 * 视频播放 UI 状态
 */
data class PlayerUiState(
    val title: String = "",
    val isPlaying: Boolean = false,
    val duration: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isFullscreen: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val subtitleTracks: List<SubtitleTrackInfo> = emptyList(),
    val selectedSubtitleIndex: Int = -1,
    val isInPipMode: Boolean = false
)
