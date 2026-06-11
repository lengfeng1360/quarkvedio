package com.somebody.quarkvedio.ui.screen.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.data.network.SseEvent
import com.somebody.quarkvedio.domain.usecase.task.RunTaskUseCase
import com.somebody.quarkvedio.ui.state.TaskLogUiState
import com.somebody.quarkvedio.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 任务日志页面 ViewModel
 * 管理任务运行和实时日志收集
 */
@HiltViewModel
class TaskLogViewModel @Inject constructor(
    private val runTaskUseCase: RunTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskLogUiState())
    val uiState: StateFlow<TaskLogUiState> = _uiState.asStateFlow()

    private var runJob: Job? = null

    /**
     * 运行任务并收集实时日志
     */
    fun runTask(taskName: String) {
        _uiState.update {
            it.copy(
                taskName = taskName,
                isRunning = true,
                logs = emptyList(),
                runResult = UiState.Loading,
                errorMessage = null
            )
        }

        runJob = viewModelScope.launch {
            try {
                val flow = runTaskUseCase(tasklist = listOf(taskName))
                flow.onEach { event ->
                    handleSseEvent(event)
                }.catch { error ->
                    _uiState.update {
                        it.copy(
                            isRunning = false,
                            runResult = UiState.Error(error.message ?: "运行出错"),
                            errorMessage = error.message
                        )
                    }
                }.collect {}
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRunning = false,
                        runResult = UiState.Error(e.message ?: "运行出错"),
                        errorMessage = e.message
                    )
                }
            }
        }
    }

    /**
     * 处理 SSE 事件
     */
    private fun handleSseEvent(event: SseEvent) {
        // 将事件数据添加到日志列表
        val logLine = formatEventLog(event)
        _uiState.update {
            it.copy(
                logs = it.logs + logLine,
                runResult = UiState.Success(true)
            )
        }
    }

    /**
     * 格式化 SSE 事件为日志字符串
     */
    private fun formatEventLog(event: SseEvent): String {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        
        return when (event.event) {
            "message" -> "[$timestamp] ${event.data}"
            "error" -> "[$timestamp] ERROR: ${event.data}"
            "done" -> "[$timestamp] 任务完成"
            else -> "[$timestamp] ${event.data}"
        }
    }

    /**
     * 停止任务运行
     */
    fun stopTask() {
        runJob?.cancel()
        runJob = null
        _uiState.update {
            it.copy(
                isRunning = false,
                runResult = UiState.Success(false)
            )
        }
    }

    /**
     * 设置自动滚动
     */
    fun setAutoScroll(enabled: Boolean) {
        _uiState.update { it.copy(isAutoScroll = enabled) }
    }

    /**
     * 清除日志
     */
    fun clearLogs() {
        _uiState.update { it.copy(logs = emptyList()) }
    }

    /**
     * 重置状态
     */
    fun resetState() {
        runJob?.cancel()
        runJob = null
        _uiState.update { TaskLogUiState() }
    }
}