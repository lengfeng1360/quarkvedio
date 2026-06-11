package com.somebody.quarkvedio.domain.repository

import com.somebody.quarkvedio.domain.model.PublicConfig
import com.somebody.quarkvedio.util.NetworkResult

/**
 * 认证 Repository 接口
 * 定义认证相关的业务方法
 */
interface AuthRepository {
    
    /**
     * 用户登录
     * 登录成功后 Cookie 会自动持久化
     */
    suspend fun login(username: String, password: String): NetworkResult<Boolean>
    
    /**
     * 用户注册
     */
    suspend fun register(
        username: String,
        password: String,
        confirmPassword: String,
        inviteCode: String
    ): NetworkResult<Boolean>
    
    /**
     * 退出登录
     * 清除 Session 和本地偏好设置
     */
    suspend fun logout(): NetworkResult<Boolean>
    
    /**
     * 获取公共配置
     */
    suspend fun getPublicConfig(): NetworkResult<PublicConfig>
    
    /**
     * 检查是否已登录
     * 返回 null 表示 DataStore 尚未加载完成
     */
    fun isLoggedIn(): kotlinx.coroutines.flow.Flow<Boolean?>
    
    /**
     * 获取当前用户名
     */
    fun getUsername(): kotlinx.coroutines.flow.Flow<String>
    
    /**
     * 检查是否为管理员
     */
    fun isAdmin(): kotlinx.coroutines.flow.Flow<Boolean>
}