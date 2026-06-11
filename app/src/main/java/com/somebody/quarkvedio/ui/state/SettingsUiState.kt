package com.somebody.quarkvedio.ui.state

/**
 * 设置页面 UI 状态
 */
data class SettingsUiState(
    val serverHost: String = "",
    val serverPort: String = "5005",
    val baseUrl: String = "",
    val username: String = "",
    val isAdmin: Boolean = false,
    val version: String = "",
    val saveConfigResult: UiState<Boolean> = UiState.Idle,
    val logoutResult: UiState<Boolean> = UiState.Idle,
    val isEditingServer: Boolean = false
)