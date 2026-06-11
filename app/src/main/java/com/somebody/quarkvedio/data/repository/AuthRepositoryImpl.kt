package com.somebody.quarkvedio.data.repository

import com.somebody.quarkvedio.data.api.AuthApiService
import com.somebody.quarkvedio.data.local.CookieStore
import com.somebody.quarkvedio.data.local.UserPreferences
import com.somebody.quarkvedio.data.model.response.PublicConfigData
import com.somebody.quarkvedio.domain.model.PublicConfig
import com.somebody.quarkvedio.domain.repository.AuthRepository
import com.somebody.quarkvedio.util.NetworkResult
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 认证 Repository 实现类
 * 处理登录/注册/退出逻辑，包含 Cookie/Session 管理
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val userPreferences: UserPreferences,
    private val cookieStore: CookieStore
) : AuthRepository {
    
    override suspend fun login(username: String, password: String): NetworkResult<Boolean> {
        return try {
            val response: Response<Unit> = authApiService.login(username, password)
            
            if (response.isSuccessful || response.code() == 302) {
                // 登录成功：Cookie 已由 CookieJar 自动保存
                // 检查是否有 session cookie 来确认登录成功
                val hasValidSession = cookieStore.hasValidSession()
                if (hasValidSession) {
                    userPreferences.saveLoginState(true, username)
                    NetworkResult.Success(true)
                } else {
                    // 302 重定向但无 cookie，可能是登录失败
                    // 有些服务器重定向到错误页面
                    NetworkResult.Error("登录失败：未获取到有效 Session")
                }
            } else {
                NetworkResult.Error("登录失败：${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "登录网络请求失败")
        }
    }
    
    override suspend fun register(
        username: String,
        password: String,
        confirmPassword: String,
        inviteCode: String
    ): NetworkResult<Boolean> {
        return try {
            val response: Response<Unit> = authApiService.register(
                username, password, confirmPassword, inviteCode
            )
            
            if (response.isSuccessful || response.code() == 302) {
                // 注册成功，重定向到登录页
                NetworkResult.Success(true)
            } else {
                NetworkResult.Error("注册失败：${response.code()} ${response.message()}")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "注册网络请求失败")
        }
    }
    
    override suspend fun logout(): NetworkResult<Boolean> {
        return try {
            val response: Response<Unit> = authApiService.logout()

            cookieStore.clear()
            userPreferences.clear()

            if (response.isSuccessful || response.code() == 302) {
                NetworkResult.Success(true)
            } else {
                NetworkResult.Success(true)
            }
        } catch (e: Exception) {
            cookieStore.clear()
            userPreferences.clear()
            NetworkResult.Error(e.localizedMessage ?: "退出登录请求失败，但本地状态已清除")
        }
    }
    
    override suspend fun getPublicConfig(): NetworkResult<PublicConfig> {
        return try {
            val response = authApiService.getPublicConfig()
            
            if (response.isSuccess()) {
                val data = response.data ?: return NetworkResult.Error("公共配置数据为空")
                NetworkResult.Success(data.toDomainModel())
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "获取公共配置失败")
        }
    }
    
    override fun isLoggedIn(): Flow<Boolean?> = userPreferences.isLoggedIn
    
    override fun getUsername(): Flow<String> = userPreferences.username
    
    override fun isAdmin(): Flow<Boolean> = userPreferences.isAdmin
    
    /**
     * DTO → Domain Model 映射扩展函数
     */
    private fun PublicConfigData.toDomainModel(): PublicConfig {
        return PublicConfig(
            version = this.version ?: "",
            savePathDefault = this.save_path_default ?: "/",
            isAdmin = this.is_admin,
            username = this.username ?: ""
        )
    }
}