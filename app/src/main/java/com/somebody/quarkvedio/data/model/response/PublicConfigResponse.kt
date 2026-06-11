package com.somebody.quarkvedio.data.model.response

import kotlinx.serialization.Serializable

/**
 * 公共配置响应数据
 * GET /api/public_config
 */
@Serializable
data class PublicConfigData(
    val version: String? = null,
    val save_path_default: String? = null,
    val is_admin: Boolean = false,
    val username: String? = null
)