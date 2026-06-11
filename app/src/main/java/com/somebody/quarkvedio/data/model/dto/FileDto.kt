package com.somebody.quarkvedio.data.model.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 文件项 DTO
 * 分享详情/保存路径中的文件信息
 */
@Serializable
data class FileItemDto(
    val fid: String? = null,
    val file_name: String? = null,
    val file_type: JsonElement? = null,
    val dir: Boolean? = null,
    val size: Long? = null,
    val created_at: JsonElement? = null,
    val updated_at: JsonElement? = null,
    val duration: Long? = null,
    val thumbnail: String? = null,
    val path: String? = null,
    val share_fid_token: String? = null,
    val pdir_fid: String? = null,
    val status: Int? = null
) {
    fun fileTypeString(): String = when (file_type) {
        is JsonPrimitive -> file_type.content
        else -> ""
    }

    fun isDirectory(): Boolean {
        if (dir == true) return true
        val type = fileTypeString()
        return type == "folder" || type == "1"
    }

    fun createdAtString(): String = formatTimestamp(created_at)

    fun updatedAtString(): String = formatTimestamp(updated_at)

    private fun formatTimestamp(value: JsonElement?): String {
        if (value == null) return ""
        return try {
            val millis = when (value) {
                is JsonPrimitive -> value.content.toLongOrNull() ?: return value.content
                else -> return ""
            }
            if (millis <= 0) return ""
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            sdf.format(Date(millis))
        } catch (_: Exception) {
            ""
        }
    }
}

/**
 * 路径信息 DTO
 */
@Serializable
data class PathInfoDto(
    val fid: String? = null,
    val name: String? = null,
    val path: String? = null,
    val parent_fid: String? = null
)

/**
 * 分享详情响应数据
 */
@Serializable
data class ShareDetailData(
    val list: List<FileItemDto>? = null,
    val stoken: String? = null,
    val pwd_id: String? = null,
    val paths: List<PathInfoDto>? = null
)

/**
 * 保存路径响应数据
 */
@Serializable
data class SavePathData(
    val list: List<FileItemDto>? = null,
    val paths: List<PathInfoDto>? = null
)
