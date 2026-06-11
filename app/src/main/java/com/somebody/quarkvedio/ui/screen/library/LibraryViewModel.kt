package com.somebody.quarkvedio.ui.screen.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.domain.repository.FsListResult
import com.somebody.quarkvedio.domain.repository.StorageInfo
import com.somebody.quarkvedio.domain.usecase.ai.AiSortUseCase
import com.somebody.quarkvedio.domain.usecase.library.GetFsListUseCase
import com.somebody.quarkvedio.ui.state.LibraryUiState
import com.somebody.quarkvedio.ui.state.UiState
import com.somebody.quarkvedio.util.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 媒体库浏览 ViewModel
 * 管理文件列表和目录导航状态
 */
data class NavigationEvent(val filePath: String, val fileName: String)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val getFsListUseCase: GetFsListUseCase,
    private val aiSortUseCase: AiSortUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    private val _navigationEvent = Channel<NavigationEvent>(Channel.BUFFERED)
    val navigationEvent = _navigationEvent.receiveAsFlow()

    /**
     * 执行 AI 智能排序
     */
    fun performAiSort() {
        val currentState = _uiState.value
        val fsList = (currentState.fileList as? UiState.Success)?.data?.content ?: return
        val fileNames = fsList.map { it.name }
        
        if (fileNames.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAiSorting = true, aiSortResult = UiState.Loading) }

            val result = aiSortUseCase(fileNames, currentState.currentPath)

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAiSorting = false,
                            aiSortResult = UiState.Success(result.data.analysis)
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAiSorting = false,
                            aiSortResult = UiState.Error(result.message)
                        )
                    }
                }
                NetworkResult.Loading -> {
                    // 已经在 Loading
                }
            }
        }
    }

    /**
     * 清除 AI 排序结果
     */
    fun clearAiSortResult() {
        _uiState.update { it.copy(aiSortResult = UiState.Idle) }
    }

    /**
     * 加载文件列表
     */
    fun loadFiles(path: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(currentPath = path, fileList = UiState.Loading) }

            val result = getFsListUseCase(path)

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            fileList = UiState.Success(result.data),
                            pathStack = buildPathStack(path)
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(fileList = UiState.Error(result.message))
                    }
                }
                NetworkResult.Loading -> {
                    // 已经设置为 Loading
                }
            }
        }
    }

    /**
     * 进入子目录
     */
    fun enterDirectory(directory: VideoFile) {
        if (directory.isDir) {
            loadFiles(directory.path)
        } else {
            viewModelScope.launch {
                _navigationEvent.send(NavigationEvent(directory.path, directory.name))
            }
        }
    }

    /**
     * 返回上一级目录
     */
    fun goBack() {
        val currentPath = _uiState.value.currentPath
        if (currentPath == "/") {
            return // 已经在根目录
        }
        
        val parentPath = currentPath.substringBeforeLast("/", "/")
        loadFiles(parentPath)
    }

    /**
     * 构建路径栈（面包屑导航）
     */
    private fun buildPathStack(path: String): List<String> {
        if (path == "/") return listOf("/")
        return path.split("/").filter { it.isNotEmpty() }
    }

    /**
     * 刷新当前目录
     */
    fun refresh() {
        loadFiles(_uiState.value.currentPath)
    }
}