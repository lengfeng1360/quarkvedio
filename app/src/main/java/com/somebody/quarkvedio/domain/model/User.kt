package com.somebody.quarkvedio.domain.model

/**
 * 用户领域模型
 * 表示当前登录用户的信息
 */
data class User(
    val username: String,
    val isAdmin: Boolean,
    val isLoggedIn: Boolean = false,
    val serverHost: String = "",
    val serverPort: Int = 0
)