package com.somebody.quarkvedio.data.model.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * 任务 DTO
 * 任务详情数据
 */
@Serializable
data class TaskDto(
    val taskname: String? = null,
    val shareurl: String? = null,
    val savepath: String? = null,
    val status: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
    val addition: TaskAdditionDto? = null
)

/**
 * 任务附加配置 DTO
 */
@Serializable
data class TaskAdditionDto(
    val plugins: Map<String, JsonElement>? = null
)

/**
 * 任务建议/搜索结果 DTO
 * GET /task_suggestions
 */
@Serializable
data class SuggestionDto(
    val shareurl: String? = null,
    val datetime: String? = null,
    val title: String? = null,
    val description: String? = null,
    val content: String? = null,
    val size: String? = null,
    val source: String? = null,
    val channel: String? = null
)