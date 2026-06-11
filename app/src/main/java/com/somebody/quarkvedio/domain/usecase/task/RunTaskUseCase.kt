package com.somebody.quarkvedio.domain.usecase.task

import com.somebody.quarkvedio.data.network.SseEvent
import com.somebody.quarkvedio.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * 运行任务用例
 * 封装运行任务并获取实时日志的逻辑
 * 返回 SSE 事件流
 */
class RunTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    /**
     * 执行运行任务操作
     * 返回实时日志流
     */
    suspend operator fun invoke(
        tasklist: List<String> = emptyList(),
        quarkTest: Boolean = false
    ): Flow<SseEvent> {
        return taskRepository.runTaskWithLog(tasklist, quarkTest)
    }
}