package com.somebody.quarkvedio.data.repository

import com.somebody.quarkvedio.data.api.TaskApiService
import com.somebody.quarkvedio.data.local.LocalTaskDataSource
import com.somebody.quarkvedio.data.local.UserPreferences
import com.somebody.quarkvedio.data.model.dto.SuggestionDto
import com.somebody.quarkvedio.data.model.dto.TaskDto
import com.somebody.quarkvedio.data.model.request.AddTaskRequest
import com.somebody.quarkvedio.data.model.request.TaskAddition as DtoTaskAddition
import com.somebody.quarkvedio.domain.model.TaskAddition as DomainTaskAddition
import com.somebody.quarkvedio.data.network.SseClient
import com.somebody.quarkvedio.data.network.SseEvent
import com.somebody.quarkvedio.domain.model.SearchResult
import com.somebody.quarkvedio.domain.model.Task
import com.somebody.quarkvedio.domain.repository.TaskRepository
import com.somebody.quarkvedio.util.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonElement
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 任务 Repository 实现类
 * 处理任务添加、资源搜索、任务运行逻辑
 */
@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskApiService: TaskApiService,
    private val sseClient: SseClient,
    private val userPreferences: UserPreferences,
    private val localTaskDataSource: LocalTaskDataSource
) : TaskRepository {
    
    override suspend fun addTask(
        taskName: String,
        shareUrl: String,
        savePath: String,
        addition: Map<String, JsonElement>?
    ): NetworkResult<Task> {
        return try {
            val request = AddTaskRequest(
                taskname = taskName,
                shareurl = shareUrl,
                savepath = savePath,
                addition = addition?.let { DtoTaskAddition(plugins = it) }
            )
            
            val response = taskApiService.addTask(request)
            
            if (response.isSuccess()) {
                val taskDto = response.data ?: return NetworkResult.Error("任务数据为空")
                val task = taskDto.toDomainModel()
                localTaskDataSource.addTask(task)
                NetworkResult.Success(task)
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "添加任务失败")
        }
    }
    
    override suspend fun searchResource(
        query: String,
        deepSearch: Boolean
    ): NetworkResult<List<SearchResult>> {
        return try {
            val deepSearchParam = if (deepSearch) "1" else null
            val response = taskApiService.searchResource(query, deepSearchParam)
            
            if (response.isSuccess()) {
                val suggestions = response.data ?: emptyList()
                NetworkResult.Success(suggestions.map { it.toDomainModel() })
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "搜索资源失败")
        }
    }
    
    override suspend fun runTaskWithLog(
        tasklist: List<String>,
        quarkTest: Boolean
    ): Flow<SseEvent> {
        return sseClient.runTaskWithLog(
            tasklist = tasklist,
            quarkTest = quarkTest
        )
    }
    
    /**
     * DTO → Domain Model 映射扩展函数
     */
    private fun TaskDto.toDomainModel(): Task {
        return Task(
            taskName = this.taskname ?: "",
            shareUrl = this.shareurl ?: "",
            savePath = this.savepath ?: "",
            status = this.status ?: "",
            createdAt = this.created_at,
            updatedAt = this.updated_at,
            addition = this.addition?.let { add ->
                DomainTaskAddition(
                    plugins = add.plugins?.mapValues { it.value.toString() }
                )
            }
        )
    }
    
    private fun SuggestionDto.toDomainModel(): SearchResult {
        return SearchResult(
            shareUrl = this.shareurl ?: "",
            datetime = this.datetime,
            title = this.title,
            description = this.content ?: this.description,
            size = this.size,
            source = this.source,
            channel = this.channel
        )
    }

    override fun observeLocalTasks(): Flow<List<Task>> = localTaskDataSource.observeTasks()

    override fun deleteLocalTask(taskName: String) = localTaskDataSource.deleteTask(taskName)
}