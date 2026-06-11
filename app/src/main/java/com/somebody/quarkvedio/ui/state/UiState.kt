package com.somebody.quarkvedio.ui.state

/**
 * 通用 UI 状态封装
 * 用于统一管理页面的加载、成功、错误状态
 */
sealed class UiState<out T> {
    /** 空闲状态 - 初始状态 */
    data object Idle : UiState<Nothing>()

    /** 加载中状态 */
    data object Loading : UiState<Nothing>()

    /** 成功状态 - 携带数据 */
    data class Success<T>(val data: T) : UiState<T>()

    /** 错误状态 - 携带错误信息 */
    data class Error(val message: String) : UiState<Nothing>()
}

/**
 * 判断 UiState 是否为成功状态
 */
val UiState<*>.isSuccess: Boolean
    get() = this is UiState.Success

/**
 * 判断 UiState 是否为加载中状态
 */
val UiState<*>.isLoading: Boolean
    get() = this is UiState.Loading

/**
 * 判断 UiState 是否为错误状态
 */
val UiState<*>.isError: Boolean
    get() = this is UiState.Error