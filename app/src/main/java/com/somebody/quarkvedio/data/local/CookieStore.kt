package com.somebody.quarkvedio.data.local

import android.content.Context
import com.somebody.quarkvedio.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Cookie
import okhttp3.HttpUrl
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cookie 持久化存储
 * 使用文件存储 Cookie，支持 Session 持久化
 */
@Singleton
class CookieStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    
    // 使用 ConcurrentHashMap 存储 Cookie
    private val cookies: ConcurrentHashMap<String, MutableList<Cookie>> = ConcurrentHashMap()
    
    // Cookie 变化通知
    private val _cookiesFlow = MutableStateFlow<List<Cookie>>(emptyList())
    val cookiesFlow: StateFlow<List<Cookie>> = _cookiesFlow.asStateFlow()
    
    // 序列化用的 JSON
    private val json = Json { ignoreUnknownKeys = true }
    
    // Cookie 存储文件
    private val cookieFile: File by lazy {
        File(context.filesDir, Constants.COOKIE_STORE_FILE_NAME)
    }
    
    init {
        loadFromFile()
    }
    
    /**
     * 保存 Cookie 到存储
     */
    fun saveCookies(url: HttpUrl, cookieList: List<Cookie>) {
        val host = url.host
        cookies[host]?.let { existingCookies ->
            // 合并新旧 Cookie，新 Cookie 覆盖旧的
            val mergedCookies = existingCookies.filter { oldCookie ->
                cookieList.none { newCookie -> newCookie.name == oldCookie.name }
            } + cookieList
            cookies[host] = mergedCookies.toMutableList()
        } ?: run {
            cookies[host] = cookieList.toMutableList()
        }
        
        // 更新 Flow
        _cookiesFlow.value = cookies.values.flatten()
        
        // 持久化到文件
        saveToFile()
    }
    
    /**
     * 加载指定 URL 的 Cookie
     */
    fun loadCookies(url: HttpUrl): List<Cookie> {
        val host = url.host
        return cookies[host]?.filter { !it.expiresAt.isExpired() } ?: emptyList()
    }
    
    /**
     * 加载所有 Cookie（用于请求拦截器）
     */
    fun loadAllCookies(): List<Cookie> {
        return cookies.values.flatten().filter { !it.expiresAt.isExpired() }
    }
    
    /**
     * 清除所有 Cookie（退出登录）
     */
    fun clear() {
        cookies.clear()
        _cookiesFlow.value = emptyList()
        if (cookieFile.exists()) {
            cookieFile.delete()
        }
    }
    
    /**
     * 检查是否有有效的 Session Cookie
     */
    fun hasValidSession(): Boolean {
        val allCookies = loadAllCookies()
        // 检查是否存在 session 类型的 Cookie
        return allCookies.any { cookie ->
            !cookie.expiresAt.isExpired() && 
            (cookie.name.contains("session", ignoreCase = true) ||
             cookie.name.contains("token", ignoreCase = true) ||
             cookie.name == "sessionid")
        }
    }
    
    /**
     * 检查 Cookie 是否过期
     */
    private fun Long.isExpired(): Boolean {
        return this != Long.MAX_VALUE && System.currentTimeMillis() > this
    }
    
    /**
     * 持久化 Cookie 到文件
     */
    private fun saveToFile() {
        scope.launch {
            try {
                val serializableCookies = cookies.entries.flatMap { (host, cookieList) ->
                    cookieList.map { cookie ->
                        SerializableCookie(
                            host = host,
                            name = cookie.name,
                            value = cookie.value,
                            expiresAt = cookie.expiresAt,
                            domain = cookie.domain,
                            path = cookie.path,
                            secure = cookie.secure,
                            httpOnly = cookie.httpOnly
                        )
                    }
                }
                val jsonString = json.encodeToString(serializableCookies)
                cookieFile.writeText(jsonString)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * 从文件加载 Cookie
     */
    private fun loadFromFile() {
        try {
            if (!cookieFile.exists()) return
            
            val jsonString = cookieFile.readText()
            val serializableCookies: List<SerializableCookie> = json.decodeFromString(jsonString)
            
            serializableCookies.forEach { serializableCookie ->
                val cookie = Cookie.Builder()
                    .name(serializableCookie.name)
                    .value(serializableCookie.value)
                    .expiresAt(serializableCookie.expiresAt)
                    .domain(serializableCookie.domain)
                    .path(serializableCookie.path)
                    .apply {
                        if (serializableCookie.secure) secure()
                        if (serializableCookie.httpOnly) httpOnly()
                    }
                    .build()
                
                val host = serializableCookie.host
                if (!cookies.containsKey(host)) {
                    cookies[host] = mutableListOf()
                }
                cookies[host]?.add(cookie)
            }
            
            _cookiesFlow.value = cookies.values.flatten()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

/**
 * 可序列化的 Cookie 数据类
 */
@Serializable
data class SerializableCookie(
    val host: String,
    val name: String,
    val value: String,
    val expiresAt: Long,
    val domain: String,
    val path: String,
    val secure: Boolean,
    val httpOnly: Boolean
)