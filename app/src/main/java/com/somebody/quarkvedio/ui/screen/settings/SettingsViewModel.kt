package com.somebody.quarkvedio.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.data.local.UserPreferences
import com.somebody.quarkvedio.domain.usecase.auth.LogoutUseCase
import com.somebody.quarkvedio.ui.state.SettingsUiState
import com.somebody.quarkvedio.ui.state.UiState
import com.somebody.quarkvedio.util.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 设置页面 ViewModel
 * 管理服务器配置和用户信息
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    /**
     * 初始化加载配置
     */
    fun loadConfig() {
        viewModelScope.launch {
            val serverHost = userPreferences.serverHost.first()
            val serverPort = userPreferences.serverPort.first().toString()
            val baseUrl = userPreferences.baseUrl.first()
            val username = userPreferences.username.first()
            val isAdmin = userPreferences.isAdmin.first()

            _uiState.update {
                it.copy(
                    serverHost = serverHost,
                    serverPort = serverPort,
                    baseUrl = baseUrl,
                    username = username,
                    isAdmin = isAdmin
                )
            }
        }
    }

    /**
     * 更新服务器主机地址
     */
    fun updateServerHost(host: String) {
        _uiState.update { it.copy(serverHost = host) }
    }

    /**
     * 更新服务器端口
     */
    fun updateServerPort(port: String) {
        _uiState.update { it.copy(serverPort = port) }
    }

    /**
     * 保存服务器配置
     */
    fun saveServerConfig() {
        viewModelScope.launch {
            val host = _uiState.value.serverHost
            val port = _uiState.value.serverPort.toIntOrNull() ?: 5005
            val baseUrl = "$host:$port"

            userPreferences.saveServerConfig(host, port)
            userPreferences.saveBaseUrl(baseUrl)

            _uiState.update {
                it.copy(
                    baseUrl = baseUrl,
                    saveConfigResult = UiState.Success(true),
                    isEditingServer = false
                )
            }
        }
    }

    /**
     * 开始编辑服务器配置
     */
    fun startEditingServer() {
        _uiState.update { it.copy(isEditingServer = true) }
    }

    /**
     * 取消编辑服务器配置
     */
    fun cancelEditingServer() {
        loadConfig()
        _uiState.update { it.copy(isEditingServer = false, saveConfigResult = UiState.Idle) }
    }

    /**
     * 退出登录
     */
    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(logoutResult = UiState.Loading) }

            val result = logoutUseCase()

            when (result) {
                is NetworkResult.Success -> {
                    userPreferences.clear()
                    _uiState.update { it.copy(logoutResult = UiState.Success(true)) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(logoutResult = UiState.Error(result.message)) }
                }
                NetworkResult.Loading -> {
                    // 已经设置为 Loading
                }
            }
        }
    }

    /**
     * 清除保存配置结果
     */
    fun clearSaveConfigResult() {
        _uiState.update { it.copy(saveConfigResult = UiState.Idle) }
    }

    /**
     * 清除退出登录结果
     */
    fun clearLogoutResult() {
        _uiState.update { it.copy(logoutResult = UiState.Idle) }
    }
}