package com.somebody.quarkvedio.data.repository

import com.somebody.quarkvedio.data.api.TaskApiService
import com.somebody.quarkvedio.data.local.LocalTaskDataSource
import com.somebody.quarkvedio.data.local.UserPreferences
import com.somebody.quarkvedio.data.model.dto.SuggestionDto
import com.somebody.quarkvedio.data.model.dto.TaskDto
import com.somebody.quarkvedio.data.model.response.ApiResponse
import com.somebody.quarkvedio.data.network.SseClient
import com.somebody.quarkvedio.data.network.SseEvent
import com.somebody.quarkvedio.domain.model.Task
import com.somebody.quarkvedio.util.NetworkResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TaskRepositoryImplTest {

    private lateinit var taskApiService: TaskApiService
    private lateinit var sseClient: SseClient
    private lateinit var userPreferences: UserPreferences
    private lateinit var localTaskDataSource: LocalTaskDataSource
    private lateinit var repository: TaskRepositoryImpl

    @Before
    fun setUp() {
        taskApiService = mockk()
        sseClient = mockk()
        userPreferences = mockk(relaxed = true)
        localTaskDataSource = mockk(relaxed = true)
        repository = TaskRepositoryImpl(taskApiService, sseClient, userPreferences, localTaskDataSource)
    }

    // ==================== addTask ====================

    @Test
    fun `addTask success persists to local storage`() = runTest {
        val taskDto = TaskDto(
            taskname = "movie1",
            shareurl = "https://pan.quark.cn/s/abc",
            savepath = "/video",
            status = "pending"
        )
        coEvery { taskApiService.addTask(any()) } returns ApiResponse(
            success = true,
            data = taskDto
        )

        val result = repository.addTask("movie1", "https://pan.quark.cn/s/abc", "/video")

        assertTrue(result is NetworkResult.Success)
        val task = (result as NetworkResult.Success).data
        assertEquals("movie1", task.taskName)
        assertEquals("https://pan.quark.cn/s/abc", task.shareUrl)
        coVerify { localTaskDataSource.addTask(any()) }
    }

    @Test
    fun `addTask API failure`() = runTest {
        coEvery { taskApiService.addTask(any()) } returns ApiResponse(
            success = false,
            message = "Invalid task"
        )

        val result = repository.addTask("movie1", "url", "/path")

        assertTrue(result is NetworkResult.Error)
        assertEquals("Invalid task", (result as NetworkResult.Error).message)
    }

    @Test
    fun `addTask null data in response`() = runTest {
        coEvery { taskApiService.addTask(any()) } returns ApiResponse(
            success = true,
            data = null
        )

        val result = repository.addTask("movie1", "url", "/path")

        // isSuccess() returns false when data is null, so it's an error
        assertTrue(result is NetworkResult.Error)
    }

    @Test
    fun `addTask network exception`() = runTest {
        coEvery { taskApiService.addTask(any()) } throws
                java.net.SocketTimeoutException("timeout")

        val result = repository.addTask("movie1", "url", "/path")

        assertTrue(result is NetworkResult.Error)
        assertTrue((result as NetworkResult.Error).message.contains("timeout"))
    }

    // ==================== searchResource ====================

    @Test
    fun `searchResource success`() = runTest {
        val suggestions = listOf(
            SuggestionDto(
                shareurl = "https://pan.quark.cn/s/xyz",
                title = "Movie Title",
                datetime = "2024-01-01",
                description = "A movie",
                size = "2GB",
                source = "quark"
            )
        )
        coEvery { taskApiService.searchResource("movie", null) } returns ApiResponse(
            success = true,
            data = suggestions
        )

        val result = repository.searchResource("movie", deepSearch = false)

        assertTrue(result is NetworkResult.Success)
        val results = (result as NetworkResult.Success).data
        assertEquals(1, results.size)
        assertEquals("Movie Title", results[0].title)
        assertEquals("https://pan.quark.cn/s/xyz", results[0].shareUrl)
    }

    @Test
    fun `searchResource deepSearch passes correct param`() = runTest {
        coEvery { taskApiService.searchResource("movie", "1") } returns ApiResponse(
            success = true,
            data = emptyList()
        )

        repository.searchResource("movie", deepSearch = true)

        coVerify { taskApiService.searchResource("movie", "1") }
    }

    @Test
    fun `searchResource failure`() = runTest {
        coEvery { taskApiService.searchResource(any(), any()) } returns ApiResponse(
            success = false,
            message = "Search failed"
        )

        val result = repository.searchResource("movie")

        assertTrue(result is NetworkResult.Error)
    }

    // ==================== local tasks ====================

    @Test
    fun `observeLocalTasks delegates to data source`() = runTest {
        val tasks = listOf(Task("task1", "", "/", "pending"))
        every { localTaskDataSource.observeTasks() } returns flowOf(tasks)

        val result = repository.observeLocalTasks().first()

        assertEquals(1, result.size)
        assertEquals("task1", result[0].taskName)
    }

    @Test
    fun `deleteLocalTask delegates to data source`() {
        repository.deleteLocalTask("task1")
        verify { localTaskDataSource.deleteTask("task1") }
    }
}
