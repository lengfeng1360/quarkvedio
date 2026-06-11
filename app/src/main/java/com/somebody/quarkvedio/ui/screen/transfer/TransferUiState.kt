package com.somebody.quarkvedio.ui.screen.transfer

import com.somebody.quarkvedio.domain.model.VideoFile

data class TransferUiState(
    val inputUrl: String = "",
    val shareUrl: String = "",
    val fileList: List<VideoFile> = emptyList(),
    val expandedDirs: Set<String> = emptySet(),
    val childFiles: Map<String, List<VideoFile>> = emptyMap(),
    val selectedItems: Set<String> = emptySet(),
    val savePath: String = "/",
    val stoken: String = "",
    val pwdId: String = "",
    val isLoading: Boolean = false,
    val isTransferring: Boolean = false,
    val error: String? = null,
    val transferResult: String? = null
) {
    val selectedCount: Int
        get() = selectedItems.size

    val hasSelection: Boolean
        get() = selectedItems.isNotEmpty()
}
