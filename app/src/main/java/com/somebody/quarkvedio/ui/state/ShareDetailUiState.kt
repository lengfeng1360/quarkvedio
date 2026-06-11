package com.somebody.quarkvedio.ui.state

import com.somebody.quarkvedio.domain.model.PathInfo
import com.somebody.quarkvedio.domain.model.SavePath
import com.somebody.quarkvedio.domain.model.ShareInfo
import com.somebody.quarkvedio.domain.model.VideoFile

/**
 * 分享详情页面 UI 状态
 */
data class ShareDetailUiState(
    // 分享详情加载状态
    val shareDetailState: UiState<ShareInfo> = UiState.Idle,
    
    // 保存路径浏览状态
    val savePathState: UiState<SavePath> = UiState.Idle,
    
    // 转存操作状态
    val transferState: UiState<Boolean> = UiState.Idle,
    
    // 当前选中的保存路径
    val selectedSavePath: String = "",
    
    // 当前浏览的保存路径目录
    val currentBrowsePath: String? = null,
    
    // 选中的文件列表（用于转存）
    val selectedFiles: Set<VideoFile> = emptySet(),
    
    // 分享 URL
    val shareUrl: String = "",
    
    // 错误消息
    val errorMessage: String? = null,
    
    // 是否显示保存路径选择对话框
    val showSavePathDialog: Boolean = false,
    
    // 转存成功消息
    val transferSuccessMessage: String? = null
)