package com.somebody.quarkvedio.data.local

import android.content.Context
import com.somebody.quarkvedio.domain.model.Task
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class LocalTaskDataSourceTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var tempDir: File
    private lateinit var context: Context
    private lateinit var dataSource: LocalTaskDataSource

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        tempDir = File(System.getProperty("java.io.tmpdir"), "test_tasks_${System.currentTimeMillis()}")
        tempDir.mkdirs()
        context = mockk()
        every { context.filesDir } returns tempDir
        dataSource = LocalTaskDataSource(context)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        tempDir.deleteRecursively()
    }

    @Test
    fun `initial state is empty`() = runTest {
        val tasks = dataSource.observeTasks().first()
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun `addTask adds to flow`() = runTest {
        val task = Task(taskName = "movie1", shareUrl = "url1", savePath = "/video", status = "pending")

        dataSource.addTask(task)
        advanceUntilIdle()

        val tasks = dataSource.observeTasks().first()
        assertEquals(1, tasks.size)
        assertEquals("movie1", tasks[0].taskName)
    }

    @Test
    fun `addTask does not duplicate by name`() = runTest {
        val task = Task(taskName = "movie1", shareUrl = "url1", savePath = "/", status = "pending")
        val task2 = Task(taskName = "movie1", shareUrl = "url2", savePath = "/other", status = "done")

        dataSource.addTask(task)
        dataSource.addTask(task2)
        advanceUntilIdle()

        val tasks = dataSource.observeTasks().first()
        assertEquals(1, tasks.size)
        assertEquals("url1", tasks[0].shareUrl)
    }

    @Test
    fun `deleteTask removes from flow`() = runTest {
        dataSource.addTask(Task("t1", "u1", "/", "pending"))
        dataSource.addTask(Task("t2", "u2", "/", "done"))
        advanceUntilIdle()

        dataSource.deleteTask("t1")
        advanceUntilIdle()

        val tasks = dataSource.observeTasks().first()
        assertEquals(1, tasks.size)
        assertEquals("t2", tasks[0].taskName)
    }

    @Test
    fun `persistence survives re-instantiation`() = runTest {
        dataSource.addTask(Task("persist1", "url1", "/", "pending"))
        advanceUntilIdle()

        // Create new instance - should load from disk
        val dataSource2 = LocalTaskDataSource(context)
        val tasks = dataSource2.observeTasks().first()

        assertEquals(1, tasks.size)
        assertEquals("persist1", tasks[0].taskName)
    }

    @Test
    fun `add multiple tasks preserves order`() = runTest {
        dataSource.addTask(Task("first", "u1", "/", "pending"))
        dataSource.addTask(Task("second", "u2", "/", "done"))
        dataSource.addTask(Task("third", "u3", "/", "pending"))
        advanceUntilIdle()

        val tasks = dataSource.observeTasks().first()
        assertEquals(3, tasks.size)
        assertEquals("first", tasks[0].taskName)
        assertEquals("second", tasks[1].taskName)
        assertEquals("third", tasks[2].taskName)
    }
}
