package com.somebody.quarkvedio.domain.model

/**
 * 公共配置领域模型
 * 表示服务端返回的基础配置信息
 */
data class PublicConfig(
    val version: String,
    val savePathDefault: String,
    val isAdmin: Boolean,
    val username: String
)