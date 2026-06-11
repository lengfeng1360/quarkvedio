package com.somebody.quarkvedio.data.network

import com.somebody.quarkvedio.data.local.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import com.somebody.quarkvedio.util.Constants
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 动态 BaseUrl 拦截器
 * 支持从 UserPreferences 读取用户配置的服务器地址，动态替换请求 URL
 */
@Singleton
class BaseUrlInterceptor @Inject constructor(
    private val userPreferences: UserPreferences
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // 获取动态 BaseUrl（使用 runBlocking 阻塞获取，因为拦截器不支持协程）
        // 注意：在应用启动时应该确保 BaseUrl 已经初始化
        val dynamicBaseUrl: HttpUrl = runBlocking {
            val url = userPreferences.baseUrl.first()
            try {
                url.toHttpUrl()
            } catch (e: Exception) {
                // 如果 URL 格式错误，返回默认值
                Constants.DEFAULT_BASE_URL.toHttpUrl()
            }
        }
        
        // 检查原始请求是否需要替换 BaseUrl
        val newUrl = replaceBaseUrl(originalRequest.url, dynamicBaseUrl)
        
        // 如果 URL 未改变，直接返回原始请求
        if (newUrl == originalRequest.url) {
            return chain.proceed(originalRequest)
        }
        
        // 创建新请求
        val newRequest = originalRequest.newBuilder()
            .url(newUrl)
            .build()
        
        return chain.proceed(newRequest)
    }
    
    /**
     * 替换请求 URL 的 BaseUrl
     * 保留原始请求的路径、查询参数、片段等
     */
    private fun replaceBaseUrl(
        originalUrl: HttpUrl,
        dynamicBaseUrl: HttpUrl
    ): HttpUrl {
        // 如果原始 URL 的 host 已经是动态 BaseUrl 的 host，则不需要替换
        if (originalUrl.host == dynamicBaseUrl.host && 
            originalUrl.port == dynamicBaseUrl.port) {
            return originalUrl
        }
        
        // 构建新的 URL
        return originalUrl.newBuilder()
            .scheme(dynamicBaseUrl.scheme)
            .host(dynamicBaseUrl.host)
            .port(dynamicBaseUrl.port)
            .build()
    }

}