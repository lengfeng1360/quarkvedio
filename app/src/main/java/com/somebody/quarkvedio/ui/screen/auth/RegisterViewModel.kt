package com.somebody.quarkvedio.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.domain.usecase.auth.RegisterUseCase
import com.somebody.quarkvedio.ui.state.RegisterUiState
import com.somebody.quarkvedio.util.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 注册页面 ViewModel
 * 管理注册状态和用户输入
 */
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    /**
     * 更新用户名输入
     */
    fun updateUsername(username: String) {
        _uiState.update { it.copy(username = username, errorMessage = null) }
    }

    /**
     * 更新密码输入
     */
    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    /**
     * 更新确认密码输入
     */
    fun updateConfirmPassword(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, errorMessage = null) }
    }

    /**
     * 更新邀请码输入
     */
    fun updateInviteCode(inviteCode: String) {
        _uiState.update { it.copy(inviteCode = inviteCode, errorMessage = null) }
    }

    /**
     * 执行注册操作
     */
    fun register() {
        val currentState = _uiState.value

        // 验证输入
        if (currentState.username.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入用户名") }
            return
        }
        if (currentState.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入密码") }
            return
        }
        if (currentState.confirmPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入确认密码") }
            return
        }
        if (currentState.password != currentState.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "两次输入的密码不一致") }
            return
        }
        if (currentState.inviteCode.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请输入邀请码") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(registerResult = com.somebody.quarkvedio.ui.state.UiState.Loading, errorMessage = null) }

            val result = registerUseCase(
                username = currentState.username,
                password = currentState.password,
                confirmPassword = currentState.confirmPassword,
                inviteCode = currentState.inviteCode
            )

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            registerResult = com.somebody.quarkvedio.ui.state.UiState.Success(true),
                            isSuccess = true,
                            errorMessage = null
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            registerResult = com.somebody.quarkvedio.ui.state.UiState.Error(result.message),
                            errorMessage = result.message
                        )
                    }
                }
                NetworkResult.Loading -> {
                    // 已经是 Loading 状态，无需处理
                }
            }
        }
    }

    /**
     * 重置注册状态
     */
    fun resetState() {
        _uiState.update { RegisterUiState() }
    }
}