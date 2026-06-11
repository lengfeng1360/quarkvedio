package com.somebody.quarkvedio.ui.screen.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.domain.model.Task
import com.somebody.quarkvedio.domain.usecase.pan.BrowseSavePathUseCase
import com.somebody.quarkvedio.domain.usecase.task.AddTaskUseCase
import com.somebody.quarkvedio.ui.state.AddTaskUiState
import com.somebody.quarkvedio.ui.state.UiState
import com.somebody.quarkvedio.util.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 添加任务页面 ViewModel
 * 管理添加任务表单状态和提交逻辑
 */
@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val addTaskUseCase: AddTaskUseCase,
    private val browseSavePathUseCase: BrowseSavePathUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

    /**
     * 更新任务名称
     */
    fun updateTaskName(name: String) {
        _uiState.update { it.copy(taskName = name, errorMessage = null) }
    }

    /**
     * 更新分享链接
     */
    fun updateShareUrl(url: String) {
        _uiState.update { it.copy(shareUrl = url, errorMessage = null) }
    }

    /**
     * 更新保存路径
     */
    fun updateSavePath(path: String) {
        _uiState.update { it.copy(savePath = path, errorMessage = null) }
    }

    /**
     * 加载保存路径列表
     */
    fun loadSavePaths(path: String? = null) {
        viewModelScope.launch {
            val result = browseSavePathUseCase(path = path)
            // 这里可以添加保存路径选择对话框的逻辑
            // 暂时简单处理
        }
    }

    /**
     * 提交添加任务
     */
    fun submitTask() {
        val currentState = _uiState.value

        // 验证输入
        if (currentState.taskName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入任务名称") }
            return
        }
        if (currentState.shareUrl.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入分享链接") }
            return
        }
        if (currentState.savePath.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请选择保存路径") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(addResult = UiState.Loading, errorMessage = null) }

            val result = addTaskUseCase(
                taskName = currentState.taskName,
                shareUrl = currentState.shareUrl,
                savePath = currentState.savePath
            )

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            addResult = UiState.Success(result.data),
                            isSuccess = true,
                            errorMessage = null
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            addResult = UiState.Error(result.message),
                            errorMessage = result.message
                        )
                    }
                }
                NetworkResult.Loading -> {
                    // 已经是 Loading 状态
                }
            }
        }
    }

    /**
     * 重置状态
     */
    fun resetState() {
        _uiState.update { AddTaskUiState() }
    }

    /**
     * 预填充分享链接（从搜索页面跳转时）
     */
    fun prefillShareUrl(shareUrl: String) {
        _uiState.update { it.copy(shareUrl = shareUrl) }
    }
}