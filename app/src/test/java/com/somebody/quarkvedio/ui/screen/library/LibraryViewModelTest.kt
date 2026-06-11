package com.somebody.quarkvedio.ui.screen.library

import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.domain.repository.FsListResult
import com.somebody.quarkvedio.domain.usecase.ai.AiSortUseCase
import com.somebody.quarkvedio.domain.usecase.library.GetFsListUseCase
import com.somebody.quarkvedio.ui.state.UiState
import com.somebody.quarkvedio.util.NetworkResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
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

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getFsListUseCase: GetFsListUseCase
    private lateinit var aiSortUseCase: AiSortUseCase
    private lateinit var viewModel: LibraryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getFsListUseCase = mockk()
        aiSortUseCase = mockk()
        viewModel = LibraryViewModel(getFsListUseCase, aiSortUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadFiles success populates file list`() = runTest {
        val files = listOf(VideoFile(name = "movie.mp4", path = "/quark/movie.mp4", size = 1024))
        val fsResult = FsListResult(content = files, total = 1, provider = "QuarkDirect")
        coEvery { getFsListUseCase("/quark") } returns NetworkResult.Success(fsResult)

        viewModel.loadFiles("/quark")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.fileList is UiState.Success)
        assertEquals("/quark", state.currentPath)
        val content = (state.fileList as UiState.Success).data.content
        assertEquals(1, content.size)
        assertEquals("movie.mp4", content[0].name)
    }

    @Test
    fun `loadFiles failure sets error`() = runTest {
        coEvery { getFsListUseCase(any()) } returns NetworkResult.Error("Network error")

        viewModel.loadFiles("/quark")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.fileList is UiState.Error)
    }

    @Test
    fun `enterDirectory with folder loads subdirectory`() = runTest {
        val folder = VideoFile(name = "movies", path = "/quark/movies", isDir = true)
        val files = listOf(VideoFile(name = "file.mp4", path = "/quark/movies/file.mp4"))
        coEvery { getFsListUseCase("/quark/movies") } returns NetworkResult.Success(
            FsListResult(content = files, total = 1, provider = "QuarkDirect")
        )

        viewModel.enterDirectory(folder)
        advanceUntilIdle()

        assertEquals("/quark/movies", viewModel.uiState.value.currentPath)
    }

    @Test
    fun `enterDirectory with file emits navigation event`() = runTest {
        val file = VideoFile(name = "video.mp4", path = "/quark/video.mp4", isDir = false)

        val eventDeferred = async { viewModel.navigationEvent.first() }
        viewModel.enterDirectory(file)
        advanceUntilIdle()

        val event = eventDeferred.await()
        assertEquals("/quark/video.mp4", event.filePath)
        assertEquals("video.mp4", event.fileName)
    }

    @Test
    fun `goBack navigates to parent directory`() = runTest {
        val files = FsListResult(content = emptyList(), total = 0, provider = "QuarkDirect")
        coEvery { getFsListUseCase(any()) } returns NetworkResult.Success(files)

        viewModel.loadFiles("/quark/movies")
        advanceUntilIdle()

        viewModel.goBack()
        advanceUntilIdle()

        assertEquals("/quark", viewModel.uiState.value.currentPath)
    }

    @Test
    fun `goBack at root does nothing`() = runTest {
        viewModel.goBack()
        assertEquals("/", viewModel.uiState.value.currentPath)
    }
}
