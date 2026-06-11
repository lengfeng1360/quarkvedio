package com.somebody.quarkvedio.data.model.request

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * 添加任务请求
 * POST /api/add_task
 */
@Serializable
data class AddTaskRequest(
    val taskname: String,
    val shareurl: String,
    val savepath: String,
    val addition: TaskAddition? = null
)

/**
 * 任务附加配置
 */
@Serializable
data class TaskAddition(
    val plugins: Map<String, JsonElement>? = null
)

/**
 * 运行任务请求
 * POST /run_script_now
 */
@Serializable
data class RunTaskRequest(
    val tasklist: List<String>? = null,
    val quark_test: Boolean? = null
)