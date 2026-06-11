package com.somebody.quarkvedio.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.domain.usecase.auth.LoginUseCase
import com.somebody.quarkvedio.ui.state.LoginUiState
import com.somebody.quarkvedio.util.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 登录页面 ViewModel
 * 管理登录状态和用户输入
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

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
     * 执行登录操作
     */
    fun login() {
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

        viewModelScope.launch {
            _uiState.update { it.copy(loginResult = com.somebody.quarkvedio.ui.state.UiState.Loading, errorMessage = null) }

            val result = loginUseCase(currentState.username, currentState.password)

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            loginResult = com.somebody.quarkvedio.ui.state.UiState.Success(true),
                            isLoggedIn = true,
                            errorMessage = null
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            loginResult = com.somebody.quarkvedio.ui.state.UiState.Error(result.message),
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
     * 重置登录状态
     */
    fun resetState() {
        _uiState.update { LoginUiState() }
    }
}