package com.somebody.quarkvedio.data.model.request

import kotlinx.serialization.Serializable

/**
 * 文件列表请求
 * POST /api/library/fs/list
 */
@Serializable
data class FsListRequest(
    val path: String,
    val refresh: Boolean? = null
)

/**
 * 文件详情请求
 * POST /api/library/fs/get
 */
@Serializable
data class FsGetRequest(
    val path: String,
    val password: String? = null
)

/**
 * 批量删除请求
 * POST /api/library/fs/delete
 */
@Serializable
data class BatchDeleteRequest(
    val paths: List<String>
)