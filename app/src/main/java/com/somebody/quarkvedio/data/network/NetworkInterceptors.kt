package com.somebody.quarkvedio.data.network

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor

/**
 * 日志拦截器
 * 记录网络请求和响应日志
 */
class LoggingInterceptor : Interceptor {
    
    companion object {
        private const val TAG = "NetworkLog"
    }
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.nanoTime()
        
        Log.d(TAG, "发送请求: ${request.method} ${request.url}")
        Log.d(TAG, "请求头: ${request.headers}")
        
        val response = chain.proceed(request)
        
        val endTime = System.nanoTime()
        val duration = (endTime - startTime) / 1_000_000 // 毫秒
        
        Log.d(TAG, "收到响应: ${response.code} ${request.url} (${duration}ms)")
        
        return response
    }
}

/**
 * Session 拦截器
 * 用于检查响应状态，处理会话过期等情况
 */
class SessionInterceptor : Interceptor {
    
    companion object {
        private const val TAG = "SessionInterceptor"
    }
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        
        // 检查是否需要重定向到登录页（后端可能返回 302）
        // 或者返回 401 未授权
        when (response.code) {
            302 -> {
                // 后端登录接口成功时会返回 302 重定向
                // 检查重定向目标是否为登录页，如果是则表示会话过期
                val location = response.header("Location")
                if (location?.contains("login") == true || location?.contains("register") == true) {
                    Log.d(TAG, "会话已过期，需要重新登录")
                }
            }
            401 -> {
                Log.d(TAG, "未授权，需要重新登录")
            }
        }
        
        return response
    }
}

/**
 * 创建 HttpLoggingInterceptor 实例
 */
fun createHttpLoggingInterceptor(): HttpLoggingInterceptor {
    return HttpLoggingInterceptor { message ->
        Log.d("OkHttp", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
}