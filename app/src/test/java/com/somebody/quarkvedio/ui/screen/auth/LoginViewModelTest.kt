package com.somebody.quarkvedio.ui.screen.auth

import com.somebody.quarkvedio.domain.usecase.auth.LoginUseCase
import com.somebody.quarkvedio.ui.state.UiState
import com.somebody.quarkvedio.util.NetworkResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var loginUseCase: LoginUseCase
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        loginUseCase = mockk()
        viewModel = LoginViewModel(loginUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login success sets isLoggedIn true`() = runTest {
        coEvery { loginUseCase("user", "pass") } returns NetworkResult.Success(true)

        viewModel.updateUsername("user")
        viewModel.updatePassword("pass")
        viewModel.login()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isLoggedIn)
        assertTrue(state.loginResult is UiState.Success)
    }

    @Test
    fun `login failure sets error message`() = runTest {
        coEvery { loginUseCase("user", "bad") } returns NetworkResult.Error("Invalid credentials")

        viewModel.updateUsername("user")
        viewModel.updatePassword("bad")
        viewModel.login()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoggedIn)
        assertEquals("Invalid credentials", state.errorMessage)
        assertTrue(state.loginResult is UiState.Error)
    }

    @Test
    fun `login with blank username shows validation error`() {
        viewModel.updatePassword("pass")
        viewModel.login()

        assertEquals("请输入用户名", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `login with blank password shows validation error`() {
        viewModel.updateUsername("user")
        viewModel.login()

        assertEquals("请输入密码", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `updateUsername clears error`() {
        viewModel.updateUsername("u")
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `resetState returns to initial`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns NetworkResult.Success(true)
        viewModel.updateUsername("user")
        viewModel.updatePassword("pass")
        viewModel.login()
        advanceUntilIdle()

        viewModel.resetState()

        val state = viewModel.uiState.value
        assertFalse(state.isLoggedIn)
        assertEquals("", state.username)
    }
}
