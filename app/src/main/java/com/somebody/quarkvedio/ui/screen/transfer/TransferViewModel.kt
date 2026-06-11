package com.somebody.quarkvedio.ui.screen.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.domain.repository.TransferItemParam
import com.somebody.quarkvedio.domain.usecase.library.GetFsListUseCase
import com.somebody.quarkvedio.domain.usecase.pan.GetShareDetailUseCase
import com.somebody.quarkvedio.domain.usecase.pan.TransferWithStructureUseCase
import com.somebody.quarkvedio.util.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val getShareDetailUseCase: GetShareDetailUseCase,
    private val transferWithStructureUseCase: TransferWithStructureUseCase,
    private val getFsListUseCase: GetFsListUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    private var originalShareUrl: String = ""

    /**
     * 更新输入的分享链接（同步到 uiState 以在 composable 重建后恢复）
     */
    fun updateInputUrl(url: String) {
        _uiState.update { it.copy(inputUrl = url) }
    }

    /**
     * 解析分享链接
     */
    fun parseShareUrl(url: String) {
        val trimmed = url.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(error = "请输入分享链接") }
            return
        }

        originalShareUrl = trimmed
        _uiState.update {
            it.copy(
                shareUrl = trimmed,
                isLoading = true,
                error = null,
                transferResult = null,
                fileList = emptyList(),
                expandedDirs = emptySet(),
                childFiles = emptyMap(),
                selectedItems = emptySet()
            )
        }

        viewModelScope.launch {
            val result = getShareDetailUseCase(trimmed)
            when (result) {
                is NetworkResult.Success -> {
                    val info = result.data
                    _uiState.update {
                        it.copy(
                            fileList = info.fileList,
                            stoken = info.stoken,
                            pwdId = info.pwdId,
                            isLoading = false
                        )
                    }
                    // 如果根目录只有一个文件夹，自动展开
                    if (info.fileList.size == 1 && info.fileList[0].isDir) {
                        expandDirectory(info.fileList[0])
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    /**
     * 展开/收起目录
     */
    fun toggleDirectory(file: VideoFile) {
        val fid = file.fid ?: return
        val isExpanded = fid in _uiState.value.expandedDirs

        if (isExpanded) {
            // 收起
            _uiState.update {
                it.copy(expandedDirs = it.expandedDirs - fid)
            }
        } else {
            // 展开：如果已有缓存则直接显示，否则加载
            if (_uiState.value.childFiles.containsKey(fid)) {
                _uiState.update {
                    it.copy(expandedDirs = it.expandedDirs + fid)
                }
            } else {
                expandDirectory(file)
            }
        }
    }

    private fun expandDirectory(file: VideoFile) {
        val fid = file.fid ?: return

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            // 构建子目录 URL
            val subShareUrl = "${originalShareUrl}#/list/share/${fid}"

            val result = getShareDetailUseCase(subShareUrl)
            when (result) {
                is NetworkResult.Success -> {
                    val children = result.data.fileList
                    // 更新 stoken（可能刷新）
                    _uiState.update {
                        it.copy(
                            childFiles = it.childFiles + (fid to children),
                            expandedDirs = it.expandedDirs + fid,
                            stoken = result.data.stoken,
                            isLoading = false
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = "展开目录失败: ${result.message}")
                    }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    /**
     * 切换文件/目录的选中状态（含父子联动）
     */
    fun toggleSelection(file: VideoFile) {
        val fid = file.fid ?: return
        val currentSelected = _uiState.value.selectedItems

        if (file.isDir) {
            // 目录：切换选中状态，同时影响所有子项
            val allDescendants = getAllDescendants(fid)
            val allCurrentlySelected = allDescendants.all { it in currentSelected }

            val newSelected = if (allCurrentlySelected) {
                currentSelected - fid - allDescendants
            } else {
                currentSelected + fid + allDescendants
            }
            _uiState.update { it.copy(selectedItems = newSelected) }
        } else {
            // 文件：切换选中状态
            val newSelected = if (fid in currentSelected) {
                currentSelected - fid
            } else {
                currentSelected + fid
            }
            _uiState.update { it.copy(selectedItems = newSelected) }

            // 更新父目录状态
            if (file.pdirFid != null) {
                updateParentSelection(file.pdirFid)
            }
        }
    }

    /**
     * 全选/取消全选
     */
    fun toggleAllSelection() {
        val state = _uiState.value
        val allVisibleFids = getAllVisibleFids()
        val allSelected = allVisibleFids.all { it in state.selectedItems }

        val newSelected = if (allSelected) {
            emptySet()
        } else {
            allVisibleFids.toSet()
        }
        _uiState.update { it.copy(selectedItems = newSelected) }
    }

    /**
     * 设置保存路径
     */
    fun setSavePath(path: String) {
        _uiState.update { it.copy(savePath = path) }
    }

    /**
     * 执行转存
     */
    fun transfer() {
        val state = _uiState.value
        if (state.selectedItems.isEmpty()) {
            _uiState.update { it.copy(error = "请至少选择一个文件") }
            return
        }
        if (state.savePath.isBlank()) {
            _uiState.update { it.copy(error = "请输入保存路径") }
            return
        }

        _uiState.update { it.copy(isTransferring = true, error = null, transferResult = null) }

        viewModelScope.launch {
            // 构建 transfer items（只传最顶层选中的项目）
            val items = buildTransferItems(state)

            val result = transferWithStructureUseCase(
                items = items,
                stoken = state.stoken,
                pwdId = state.pwdId,
                baseSavePath = state.savePath
            )

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isTransferring = false,
                            transferResult = "转存成功！"
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(isTransferring = false, error = "转存失败: ${result.message}")
                    }
                }
                NetworkResult.Loading -> {}
            }
        }
    }

    /**
     * 清除错误/结果消息
     */
    fun clearMessages() {
        _uiState.update { it.copy(error = null, transferResult = null) }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取所有可见文件的 fid（包括已展开的子目录）
     */
    private fun getAllVisibleFids(): List<String> {
        val state = _uiState.value
        val result = mutableListOf<String>()
        collectFids(state.fileList, state, result)
        return result
    }

    private fun collectFids(files: List<VideoFile>, state: TransferUiState, result: MutableList<String>) {
        for (file in files) {
            val fid = file.fid ?: continue
            result.add(fid)
            if (file.isDir && fid in state.expandedDirs) {
                val children = state.childFiles[fid] ?: emptyList()
                collectFids(children, state, result)
            }
        }
    }

    /**
     * 获取目录的所有后代 fid
     */
    private fun getAllDescendants(dirFid: String): Set<String> {
        val state = _uiState.value
        val descendants = mutableSetOf<String>()
        collectDescendants(dirFid, state, descendants)
        return descendants
    }

    private fun collectDescendants(dirFid: String, state: TransferUiState, result: MutableSet<String>) {
        val children = state.childFiles[dirFid] ?: return
        for (child in children) {
            val childFid = child.fid ?: continue
            result.add(childFid)
            if (child.isDir && childFid in state.expandedDirs) {
                collectDescendants(childFid, state, result)
            }
        }
    }

    /**
     * 更新父目录的选中状态（子项全部选中则自动选中父项）
     */
    private fun updateParentSelection(parentFid: String) {
        val state = _uiState.value
        val children = state.childFiles[parentFid] ?: return
        val allChildrenSelected = children.all { it.fid in state.selectedItems }

        val newSelected = if (allChildrenSelected) {
            state.selectedItems + parentFid
        } else {
            state.selectedItems - parentFid
        }
        _uiState.update { it.copy(selectedItems = newSelected) }

        // 递归更新更上层的父目录
        // 找到 parentFid 的父目录
        val parentFile = findFileByFid(parentFid, state.fileList, state)
        if (parentFile?.pdirFid != null) {
            updateParentSelection(parentFile.pdirFid)
        }
    }

    private fun findFileByFid(fid: String, files: List<VideoFile>, state: TransferUiState): VideoFile? {
        for (file in files) {
            if (file.fid == fid) return file
            if (file.isDir && file.fid in state.expandedDirs) {
                val children = state.childFiles[file.fid] ?: emptyList()
                val found = findFileByFid(fid, children, state)
                if (found != null) return found
            }
        }
        return null
    }

    /**
     * 构建转存 items（过滤掉父项已选中的子项）
     */
    private fun buildTransferItems(state: TransferUiState): List<TransferItemParam> {
        val result = mutableListOf<TransferItemParam>()
        buildItemsRecursive(state.fileList, state, result, "")
        return result
    }

    private fun buildItemsRecursive(
        files: List<VideoFile>,
        state: TransferUiState,
        result: MutableList<TransferItemParam>,
        parentPath: String
    ) {
        for (file in files) {
            val fid = file.fid ?: continue
            val isParentSelected = isAncestorSelected(file, state)

            if (fid in state.selectedItems && !isParentSelected) {
                // 这个项目被选中，且其父项未被选中
                val relativePath = if (parentPath.isEmpty()) file.name else "$parentPath/${file.name}"
                result.add(
                    TransferItemParam(
                        fid = fid,
                        fidToken = file.shareFidToken ?: "",
                        relativePath = relativePath
                    )
                )
            } else if (file.isDir && fid in state.expandedDirs && !isParentSelected) {
                // 目录未被选中但已展开，继续检查子项
                val children = state.childFiles[fid] ?: emptyList()
                val childPath = if (parentPath.isEmpty()) file.name else "$parentPath/${file.name}"
                buildItemsRecursive(children, state, result, childPath)
            }
        }
    }

    private fun isAncestorSelected(file: VideoFile, state: TransferUiState): Boolean {
        var current: VideoFile? = file
        while (current != null) {
            val parentFid = current.pdirFid
            if (parentFid != null) {
                if (parentFid in state.selectedItems) return true
                current = findFileByFid(parentFid, state.fileList, state)
            } else {
                break
            }
        }
        return false
    }
}
