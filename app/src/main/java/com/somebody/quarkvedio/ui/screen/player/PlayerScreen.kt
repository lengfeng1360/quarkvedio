package com.somebody.quarkvedio.ui.screen.player

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.pm.ActivityInfo
import android.os.Build
import android.util.Rational
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Forward30
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPicture
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.somebody.quarkvedio.PipStateHolder
import com.somebody.quarkvedio.ui.state.SubtitleTrackInfo
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    filePath: String,
    title: String,
    navController: NavController,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    var currentPosition by remember { mutableLongStateOf(0L) }
    var controlsVisible by remember { mutableStateOf(true) }
    val isInPipMode by PipStateHolder.isInPipMode.collectAsState()

    val exoPlayer = remember { ExoPlayer.Builder(context).build() }

    // 更新全局播放状态（用于 PiP 触发）
    LaunchedEffect(uiState.isPlaying) {
        PipStateHolder.isVideoPlaying = uiState.isPlaying
    }

    LaunchedEffect(filePath, title) {
        viewModel.initializePlayer(exoPlayer, filePath, title)
    }

    LaunchedEffect(uiState.isPlaying) {
        while (uiState.isPlaying) {
            currentPosition = exoPlayer.currentPosition
            delay(1000)
        }
    }

    // 控制栏自动隐藏：播放中 4 秒无操作自动隐藏
    LaunchedEffect(controlsVisible, uiState.isPlaying) {
        if (controlsVisible && uiState.isPlaying) {
            delay(4000)
            controlsVisible = false
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                Lifecycle.Event.ON_RESUME -> { if (uiState.isPlaying) exoPlayer.play() }
                Lifecycle.Event.ON_STOP -> exoPlayer.stop()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.saveCurrentPosition()
            PipStateHolder.isVideoPlaying = false
            viewModel.releasePlayer()
            exoPlayer.release()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    controlsVisible = !controlsVisible
                }
        )

        AnimatedVisibility(
            visible = controlsVisible && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            PlayerControlOverlay(
                title = uiState.title,
                isPlaying = uiState.isPlaying,
                currentPosition = currentPosition,
                duration = uiState.duration,
                playbackSpeed = uiState.playbackSpeed,
                isLoading = uiState.isLoading,
                isFullscreen = uiState.isFullscreen,
                subtitleTracks = uiState.subtitleTracks,
                selectedSubtitleIndex = uiState.selectedSubtitleIndex,
                onPlayPause = { viewModel.togglePlayPause() },
                onSeek = { position ->
                    viewModel.seekTo(position)
                    currentPosition = position
                },
                onReplay10 = {
                    val target = (currentPosition - 10000).coerceAtLeast(0)
                    viewModel.seekTo(target)
                    currentPosition = target
                },
                onSkip30 = {
                    val target = (currentPosition + 30000).coerceAtMost(uiState.duration)
                    viewModel.seekTo(target)
                    currentPosition = target
                },
                onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                onFullscreenToggle = {
                    val newFullscreen = !uiState.isFullscreen
                    viewModel.setFullscreen(newFullscreen)
                    activity.requestedOrientation = if (newFullscreen) {
                        ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    }
                    val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    if (newFullscreen) {
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                        controller.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    } else {
                        controller.show(WindowInsetsCompat.Type.systemBars())
                    }
                },
                onPipToggle = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val params = PictureInPictureParams.Builder()
                            .setAspectRatio(Rational(16, 9))
                            .build()
                        activity.enterPictureInPictureMode(params)
                    }
                },
                onSubtitleSelect = { viewModel.selectSubtitle(it) },
                onBack = { navController.popBackStack() },
                formatTime = { viewModel.formatTime(it) }
            )
        }
    }
}

@Composable
fun PlayerControlOverlay(
    title: String,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    playbackSpeed: Float,
    isLoading: Boolean,
    isFullscreen: Boolean,
    subtitleTracks: List<SubtitleTrackInfo>,
    selectedSubtitleIndex: Int,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onReplay10: () -> Unit,
    onSkip30: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onFullscreenToggle: () -> Unit,
    onPipToggle: () -> Unit,
    onSubtitleSelect: (Int) -> Unit,
    onBack: () -> Unit,
    formatTime: (Long) -> String
) {
    var sliderPosition by remember { mutableLongStateOf(0L) }
    var isDragging by remember { mutableStateOf(false) }
    var subtitleMenuExpanded by remember { mutableStateOf(false) }

    if (!isDragging) {
        sliderPosition = currentPosition
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部渐变遮罩 + 控制栏
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)
                    )
                )
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "返回", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 中间播放控制
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = Color.White,
                    strokeWidth = 3.dp
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onReplay10,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Replay10,
                            contentDescription = "回退10秒",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    IconButton(
                        onClick = onPlayPause,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "暂停" else "播放",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    IconButton(
                        onClick = onSkip30,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Forward30,
                            contentDescription = "前进30秒",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }

        // 底部渐变遮罩 + 控制栏
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Column {
                // 进度条
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTime(sliderPosition),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = sliderPosition.toFloat(),
                        onValueChange = {
                            sliderPosition = it.toLong()
                            isDragging = true
                        },
                        onValueChangeFinished = {
                            onSeek(sliderPosition)
                            isDragging = false
                        },
                        valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatTime(duration),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                // 速度、字幕、画中画和全屏控制
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val speeds = listOf(0.5f, 1.0f, 1.5f, 2.0f)
                        speeds.forEach { speed ->
                            FilledTonalButton(
                                onClick = { onSpeedChange(speed) },
                                modifier = Modifier.padding(horizontal = 2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${speed}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (playbackSpeed == speed) {
                                        Color.White
                                    } else {
                                        Color.White.copy(alpha = 0.6f)
                                    },
                                    fontWeight = if (playbackSpeed == speed) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // 字幕选择
                        if (subtitleTracks.isNotEmpty()) {
                            Box {
                                IconButton(onClick = { subtitleMenuExpanded = true }) {
                                    Icon(
                                        Icons.Rounded.ClosedCaption,
                                        contentDescription = "字幕",
                                        tint = if (selectedSubtitleIndex >= 0) Color.Yellow else Color.White
                                    )
                                }
                                DropdownMenu(
                                    expanded = subtitleMenuExpanded,
                                    onDismissRequest = { subtitleMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("关闭字幕") },
                                        onClick = {
                                            onSubtitleSelect(-1)
                                            subtitleMenuExpanded = false
                                        }
                                    )
                                    subtitleTracks.forEach { track ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(track.label ?: track.language ?: "轨道 ${track.index}")
                                            },
                                            onClick = {
                                                onSubtitleSelect(track.index)
                                                subtitleMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // 画中画
                        IconButton(onClick = onPipToggle) {
                            Icon(
                                Icons.Rounded.PictureInPicture,
                                contentDescription = "画中画",
                                tint = Color.White
                            )
                        }

                        // 全屏
                        IconButton(onClick = onFullscreenToggle) {
                            Icon(
                                if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = if (isFullscreen) "退出全屏" else "全屏",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
