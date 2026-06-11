package com.somebody.quarkvedio.data.local

import android.content.Context
import com.somebody.quarkvedio.domain.model.Task
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class SerializableTask(
    val taskName: String,
    val shareUrl: String,
    val savePath: String,
    val status: String = "pending",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * 本地任务数据源
 * 基于 JSON 文件持久化用户已添加的任务，弥补服务端缺少任务列表 API 的不足
 */
@Singleton
class LocalTaskDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private val file: File get() = File(context.filesDir, "local_tasks.json")

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())

    init {
        _tasks.value = loadFromDisk()
    }

    fun observeTasks(): Flow<List<Task>> = _tasks.asStateFlow()

    fun addTask(task: Task) {
        _tasks.update { current ->
            if (current.any { it.taskName == task.taskName }) current
            else current + task
        }
        saveToDisk()
    }

    fun deleteTask(taskName: String) {
        _tasks.update { current -> current.filter { it.taskName != taskName } }
        saveToDisk()
    }

    private fun loadFromDisk(): List<Task> {
        return try {
            if (!file.exists()) return emptyList()
            val text = file.readText()
            if (text.isBlank()) return emptyList()
            json.decodeFromString<List<SerializableTask>>(text).map { it.toDomain() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveToDisk() {
        try {
            val serializable = _tasks.value.map { it.toSerializable() }
            file.writeText(json.encodeToString(serializable))
        } catch (_: Exception) { }
    }
}

private fun SerializableTask.toDomain() = Task(
    taskName = taskName,
    shareUrl = shareUrl,
    savePath = savePath,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun Task.toSerializable() = SerializableTask(
    taskName = taskName,
    shareUrl = shareUrl,
    savePath = savePath,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt
)
