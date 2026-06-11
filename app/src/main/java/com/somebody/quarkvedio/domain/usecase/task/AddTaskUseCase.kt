package com.somebody.quarkvedio.domain.usecase.task

import com.somebody.quarkvedio.domain.model.Task
import com.somebody.quarkvedio.domain.repository.TaskRepository
import com.somebody.quarkvedio.util.NetworkResult
import kotlinx.serialization.json.JsonElement
import javax.inject.Inject

/**
 * 添加任务用例
 * 封装添加转存任务的逻辑
 */
class AddTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    /**
     * 执行添加任务操作
     */
    suspend operator fun invoke(
        taskName: String,
        shareUrl: String,
        savePath: String,
        addition: Map<String, JsonElement>? = null
    ): NetworkResult<Task> {
        return taskRepository.addTask(taskName, shareUrl, savePath, addition)
    }
}