package com.somebody.quarkvedio.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * 认证状态 ViewModel
 * 用于导航图中的认证守卫逻辑
 * 提供登录状态供 NavGraph 判断起始页面
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    /**
     * 是否已登录的状态流
     * NavGraph 通过此状态决定退出登录后的跳转
     */
    val isLoggedIn: StateFlow<Boolean> = authRepository.isLoggedIn()
        .map { it == true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    /**
     * 当前用户名
     */
    val username: StateFlow<String> = authRepository.getUsername()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )
}
