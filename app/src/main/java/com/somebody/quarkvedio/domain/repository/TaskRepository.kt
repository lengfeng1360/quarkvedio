package com.somebody.quarkvedio.domain.repository

import com.somebody.quarkvedio.domain.model.SearchResult
import com.somebody.quarkvedio.domain.model.Task
import com.somebody.quarkvedio.data.network.SseEvent
import com.somebody.quarkvedio.util.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonElement

/**
 * 任务 Repository 接口
 * 定义任务管理相关的业务方法
 */
interface TaskRepository {

    /**
     * 添加任务
     */
    suspend fun addTask(
        taskName: String,
        shareUrl: String,
        savePath: String,
        addition: Map<String, JsonElement>? = null
    ): NetworkResult<Task>

    /**
     * 搜索资源
     */
    suspend fun searchResource(
        query: String,
        deepSearch: Boolean = false
    ): NetworkResult<List<SearchResult>>

    /**
     * 运行任务并获取实时日志
     * 返回 SSE 事件流
     */
    suspend fun runTaskWithLog(
        tasklist: List<String> = emptyList(),
        quarkTest: Boolean = false
    ): Flow<SseEvent>

    /**
     * 观察本地任务列表（Flow）
     */
    fun observeLocalTasks(): Flow<List<Task>>

    /**
     * 删除本地任务
     */
    fun deleteLocalTask(taskName: String)
}