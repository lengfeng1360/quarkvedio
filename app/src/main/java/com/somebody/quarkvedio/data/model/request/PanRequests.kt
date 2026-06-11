package com.somebody.quarkvedio.data.model.request

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * 获取分享详情请求
 * POST /get_share_detail
 */
@Serializable
data class ShareDetailRequest(
    val shareurl: String,
    val task: JsonElement? = null,
    val magic_regex: JsonElement? = null
)

/**
 * 转存文件请求（简单）
 * POST /api/transfer
 */
@Serializable
data class TransferRequest(
    val fids: List<String>,
    val fid_tokens: List<String>,
    val stoken: String,
    val pwd_id: String,
    val save_path: String
)

/**
 * 转存文件请求（保留目录结构）
 * POST /api/transfer_with_structure
 */
@Serializable
data class TransferStructureRequest(
    val items: List<TransferItem>,
    val stoken: String,
    val pwd_id: String,
    val base_save_path: String
)

/**
 * 转存文件项
 */
@Serializable
data class TransferItem(
    val fid: String,
    val fid_token: String,
    val relative_path: String? = null
)

/**
 * 删除文件请求
 * POST /delete_file
 */
@Serializable
data class DeleteFileRequest(
    val fid: String
)