package com.somebody.quarkvedio.data.model.response

import kotlinx.serialization.Serializable

/**
 * 通用 API 响应模型
 * 所有后端 API 响应的基本结构
 */
@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val code: Int? = null
) {
    /**
     * 判断响应是否成功
     */
    fun isSuccess(): Boolean = success && data != null
    
    /**
     * 获取错误信息
     */
    fun getErrorMessage(): String = message ?: "未知错误"
}