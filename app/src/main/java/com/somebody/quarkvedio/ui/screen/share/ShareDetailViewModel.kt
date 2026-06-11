package com.somebody.quarkvedio.ui.screen.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.domain.usecase.library.GetFsListUseCase
import com.somebody.quarkvedio.domain.usecase.pan.GetShareDetailUseCase
import com.somebody.quarkvedio.domain.usecase.pan.TransferFileUseCase
import com.somebody.quarkvedio.ui.state.ShareDetailUiState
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
 * 分享详情页面 ViewModel
 * 管理分享详情浏览和文件转存逻辑
 */
@HiltViewModel
class ShareDetailViewModel @Inject constructor(
    private val getShareDetailUseCase: GetShareDetailUseCase,
    private val getFsListUseCase: GetFsListUseCase,
    private val transferFileUseCase: TransferFileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShareDetailUiState())
    val uiState: StateFlow<ShareDetailUiState> = _uiState.asStateFlow()

    /**
     * 加载分享详情
     */
    fun loadShareDetail(shareUrl: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(shareUrl = shareUrl, shareDetailState = UiState.Loading, errorMessage = null) }

            val result = getShareDetailUseCase(shareUrl)

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            shareDetailState = UiState.Success(result.data),
                            errorMessage = null
                        )
                    }
                    // 加载默认保存路径（使用 library API）
                    loadSavePaths("/")
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            shareDetailState = UiState.Error(result.message),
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
     * 加载保存路径列表（使用 library API）
     */
    fun loadSavePaths(path: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(savePathState = UiState.Loading, currentBrowsePath = path) }

            val requestPath = path ?: "/"
            val result = getFsListUseCase(requestPath)

            when (result) {
                is NetworkResult.Success -> {
                    val fsListResult = result.data
                    // 只显示文件夹
                    val folders = fsListResult.content.filter { it.isDir }
                    val savePath = com.somebody.quarkvedio.domain.model.SavePath(
                        fileList = folders,
                        paths = emptyList()
                    )
                    _uiState.update {
                        it.copy(
                            savePathState = UiState.Success(savePath),
                            currentBrowsePath = requestPath,
                            errorMessage = null
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            savePathState = UiState.Error(result.message),
                            errorMessage = result.message
                        )
                    }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    /**
     * 选择/取消选择文件
     */
    fun toggleFileSelection(file: VideoFile) {
        val currentSelected = _uiState.value.selectedFiles
        val newSelected = if (file in currentSelected) {
            currentSelected - file
        } else {
            currentSelected + file
        }
        _uiState.update { it.copy(selectedFiles = newSelected) }
    }

    /**
     * 选择保存路径
     */
    fun selectSavePath(path: String) {
        _uiState.update { it.copy(selectedSavePath = path) }
    }

    /**
     * 显示/隐藏保存路径选择对话框
     */
    fun toggleSavePathDialog(show: Boolean) {
        _uiState.update { it.copy(showSavePathDialog = show) }
    }

    /**
     * 执行转存操作
     */
    fun transferFiles() {
        val currentState = _uiState.value
        val shareInfo = (currentState.shareDetailState as? UiState.Success)?.data

        if (shareInfo == null) {
            _uiState.update { it.copy(errorMessage = "分享信息未加载") }
            return
        }

        if (currentState.selectedFiles.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "请选择要转存的文件") }
            return
        }

        if (currentState.selectedSavePath.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请选择保存路径") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(transferState = UiState.Loading, errorMessage = null) }

            val fids = currentState.selectedFiles.mapNotNull { it.fid }
            val fidTokens = currentState.selectedFiles.mapNotNull { it.path }

            val result = transferFileUseCase(
                fids = fids,
                fidTokens = fidTokens,
                stoken = shareInfo.stoken,
                pwdId = shareInfo.pwdId,
                savePath = currentState.selectedSavePath
            )

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            transferState = UiState.Success(true),
                            transferSuccessMessage = "转存成功！",
                            selectedFiles = emptySet(),
                            errorMessage = null
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            transferState = UiState.Error(result.message),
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
     * 清除成功消息
     */
    fun clearTransferSuccessMessage() {
        _uiState.update { it.copy(transferSuccessMessage = null) }
    }

    /**
     * 重置状态
     */
    fun resetState() {
        _uiState.update { ShareDetailUiState() }
    }
}