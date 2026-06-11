package com.somebody.quarkvedio.ui.state

import com.somebody.quarkvedio.data.network.SseEvent
import com.somebody.quarkvedio.domain.model.Task

/**
 * 添加任务 UI 状态
 */
data class AddTaskUiState(
    val taskName: String = "",
    val shareUrl: String = "",
    val savePath: String = "/",
    val addResult: UiState<Task> = UiState.Idle,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

/**
 * 任务日志 UI 状态
 */
data class TaskLogUiState(
    val taskName: String = "",
    val logs: List<String> = emptyList(),
    val isRunning: Boolean = false,
    val isAutoScroll: Boolean = true,
    val runResult: UiState<Boolean> = UiState.Idle,
    val errorMessage: String? = null
)