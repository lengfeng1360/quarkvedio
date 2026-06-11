package com.somebody.quarkvedio.ui.state

import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.domain.repository.FsListResult
import com.somebody.quarkvedio.domain.repository.StorageInfo

/**
 * 媒体库浏览 UI 状态
 */
data class LibraryUiState(
    val currentPath: String = "/",
    val fileList: UiState<FsListResult> = UiState.Idle,
    val storageInfo: UiState<StorageInfo> = UiState.Idle,
    val pathStack: List<String> = listOf("/"),
    val isAiSorting: Boolean = false,
    val aiSortResult: UiState<String> = UiState.Idle
)