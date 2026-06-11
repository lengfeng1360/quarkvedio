package com.somebody.quarkvedio.data.repository

import com.somebody.quarkvedio.data.api.AuthApiService
import com.somebody.quarkvedio.data.local.CookieStore
import com.somebody.quarkvedio.data.local.UserPreferences
import com.somebody.quarkvedio.data.model.response.ApiResponse
import com.somebody.quarkvedio.data.model.response.PublicConfigData
import com.somebody.quarkvedio.util.NetworkResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response as RetrofitResponse

class AuthRepositoryImplTest {

    private lateinit var authApiService: AuthApiService
    private lateinit var userPreferences: UserPreferences
    private lateinit var cookieStore: CookieStore
    private lateinit var repository: AuthRepositoryImpl

    @Before
    fun setUp() {
        authApiService = mockk()
        userPreferences = mockk(relaxed = true)
        cookieStore = mockk(relaxed = true)
        repository = AuthRepositoryImpl(authApiService, userPreferences, cookieStore)
    }

    // ==================== login ====================

    @Test
    fun `login success with valid session`() = runTest {
        coEvery { authApiService.login("user", "pass") } returns
                RetrofitResponse.success(null)
        every { cookieStore.hasValidSession() } returns true

        val result = repository.login("user", "pass")

        assertTrue(result is NetworkResult.Success)
        assertEquals(true, (result as NetworkResult.Success).data)
        coVerify { userPreferences.saveLoginState(true, "user") }
    }

    @Test
    fun `login failure with 302 but no session`() = runTest {
        // Retrofit treats 302 as successful redirect (code >= 200 && < 300 is success for Retrofit)
        // But we mock it as successful with no valid session cookie
        coEvery { authApiService.login("user", "bad") } returns
                RetrofitResponse.success(null)
        every { cookieStore.hasValidSession() } returns false

        val result = repository.login("user", "bad")

        assertTrue(result is NetworkResult.Error)
        assertTrue((result as NetworkResult.Error).message.contains("Session"))
    }

    @Test
    fun `login failure network exception`() = runTest {
        coEvery { authApiService.login(any(), any()) } throws
                java.net.ConnectException("Connection refused")

        val result = repository.login("user", "pass")

        assertTrue(result is NetworkResult.Error)
        assertTrue((result as NetworkResult.Error).message.contains("Connection refused"))
    }

    // ==================== register ====================

    @Test
    fun `register success`() = runTest {
        coEvery {
            authApiService.register("user", "pass", "pass", "code")
        } returns RetrofitResponse.success(null)

        val result = repository.register("user", "pass", "pass", "code")

        assertTrue(result is NetworkResult.Success)
        assertEquals(true, (result as NetworkResult.Success).data)
    }

    @Test
    fun `register failure`() = runTest {
        val errorBody = "".toResponseBody()
        coEvery {
            authApiService.register(any(), any(), any(), any())
        } returns RetrofitResponse.error(400, errorBody)

        val result = repository.register("user", "pass", "pass", "code")

        assertTrue(result is NetworkResult.Error)
    }

    // ==================== logout ====================

    @Test
    fun `logout always clears local state`() = runTest {
        val errorBody = "".toResponseBody()
        coEvery { authApiService.logout() } returns
                RetrofitResponse.error(500, errorBody)

        val result = repository.logout()

        assertTrue(result is NetworkResult.Success)
        coVerify { cookieStore.clear() }
        coVerify { userPreferences.clear() }
    }

    // ==================== getPublicConfig ====================

    @Test
    fun `getPublicConfig success`() = runTest {
        val configData = PublicConfigData(
            version = "1.0.0",
            save_path_default = "/video",
            is_admin = true,
            username = "testuser"
        )
        coEvery { authApiService.getPublicConfig() } returns ApiResponse(
            success = true,
            data = configData
        )

        val result = repository.getPublicConfig()

        assertTrue(result is NetworkResult.Success)
        val config = (result as NetworkResult.Success).data
        assertEquals("1.0.0", config.version)
        assertEquals("testuser", config.username)
        assertTrue(config.isAdmin)
    }

    @Test
    fun `getPublicConfig failure`() = runTest {
        coEvery { authApiService.getPublicConfig() } returns ApiResponse(
            success = false,
            message = "Unauthorized"
        )

        val result = repository.getPublicConfig()

        assertTrue(result is NetworkResult.Error)
        assertEquals("Unauthorized", (result as NetworkResult.Error).message)
    }

    @Test
    fun `getPublicConfig null data`() = runTest {
        coEvery { authApiService.getPublicConfig() } returns ApiResponse(
            success = true,
            data = null
        )

        val result = repository.getPublicConfig()

        assertTrue(result is NetworkResult.Error)
    }
}
