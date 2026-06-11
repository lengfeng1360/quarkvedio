package com.somebody.quarkvedio.data.network

import com.somebody.quarkvedio.data.local.CookieStore
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp CookieJar 实现
 * 用于自动管理 Cookie 的保存和加载
 */
@Singleton
class CookieJarImpl @Inject constructor(
    private val cookieStore: CookieStore
) : CookieJar {
    
    /**
     * 从响应中保存 Cookie
     */
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookieStore.saveCookies(url, cookies)
    }
    
    /**
     * 为请求加载 Cookie
     */
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore.loadCookies(url)
    }
}