package com.somebody.quarkvedio.domain.model

/**
 * 任务领域模型
 * 表示一个转存/处理任务
 */
data class Task(
    val taskName: String,
    val shareUrl: String,
    val savePath: String,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val addition: TaskAddition? = null
)

/**
 * 任务附加配置领域模型
 */
data class TaskAddition(
    val plugins: Map<String, String>? = null
)