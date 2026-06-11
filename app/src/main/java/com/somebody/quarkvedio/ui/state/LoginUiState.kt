package com.somebody.quarkvedio.ui.state

import com.somebody.quarkvedio.domain.model.PublicConfig

/**
 * 登录页面 UI 状态
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val loginResult: UiState<Boolean> = UiState.Idle,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false
)

/**
 * 注册页面 UI 状态
 */
data class RegisterUiState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val inviteCode: String = "",
    val registerResult: UiState<Boolean> = UiState.Idle,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)