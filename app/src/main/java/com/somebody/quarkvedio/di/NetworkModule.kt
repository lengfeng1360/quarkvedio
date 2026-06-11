package com.somebody.quarkvedio.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.somebody.quarkvedio.data.api.AiApiService
import com.somebody.quarkvedio.data.api.AlistApiService
import com.somebody.quarkvedio.data.api.AuthApiService
import com.somebody.quarkvedio.data.api.QuarkPanApiService
import com.somebody.quarkvedio.data.api.TaskApiService
import com.somebody.quarkvedio.data.local.CookieStore
import com.somebody.quarkvedio.data.local.UserPreferences
import com.somebody.quarkvedio.data.network.BaseUrlInterceptor
import com.somebody.quarkvedio.data.network.CookieJarImpl
import com.somebody.quarkvedio.data.network.SseClient
import com.somebody.quarkvedio.data.network.createHttpLoggingInterceptor
import com.somebody.quarkvedio.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import okhttp3.OkHttpClient
import retrofit2.Converter
import retrofit2.Retrofit
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

/**
 * 网络层依赖注入模块
 * 提供 OkHttpClient、Retrofit、API Service 等实例
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 限定符常量
    const val DEFAULT_OKHTTP = "default_okhttp"
    const val SSE_OKHTTP = "sse_okhttp"

    /**
     * 提供 JSON 序列化配置
     */
    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            explicitNulls = false
        }
    }

    /**
     * 提供 CookieJar 实现
     */
    @Provides
    @Singleton
    fun provideCookieJar(cookieStore: CookieStore): CookieJarImpl {
        return CookieJarImpl(cookieStore)
    }

    /**
     * 提供 OkHttpClient（用于 Retrofit）
     */
    @Provides
    @Singleton
    @Named(DEFAULT_OKHTTP)
    fun provideOkHttpClient(
        cookieJar: CookieJarImpl,
        baseUrlInterceptor: BaseUrlInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(Constants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(Constants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .cookieJar(cookieJar)
            .addInterceptor(baseUrlInterceptor)
            .addInterceptor(createHttpLoggingInterceptor())
            .build()
    }

    /**
     * 提供 SSE 专用 OkHttpClient（长连接配置）
     */
    @Provides
    @Singleton
    @Named(SSE_OKHTTP)
    fun provideSseOkHttpClient(
        cookieJar: CookieJarImpl,
        baseUrlInterceptor: BaseUrlInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(Constants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.SSE_TIMEOUT_SECONDS, TimeUnit.SECONDS) // SSE 需要更长的超时时间
            .writeTimeout(Constants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .cookieJar(cookieJar)
            .addInterceptor(baseUrlInterceptor)
            .build()
    }

    /**
     * 提供 Retrofit 实例
     */
    @Provides
    @Singleton
    @OptIn(ExperimentalSerializationApi::class)
    fun provideRetrofit(
        @Named(DEFAULT_OKHTTP) okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(Constants.DEFAULT_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(UnitConverterFactory)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    /**
     * 自定义 ConverterFactory，处理返回类型为 Unit 的接口
     * 避免服务器返回 HTML 时 Retrofit 尝试用 JSON 解析器反序列化而抛异常
     * （如登录/注册接口返回 302 重定向后的 HTML 页面）
     */
    private object UnitConverterFactory : Converter.Factory() {
        override fun responseBodyConverter(
            type: Type,
            annotations: Array<out Annotation>,
            retrofit: Retrofit
        ): Converter<ResponseBody, *>? {
            if (type == Unit::class.java) {
                return Converter<ResponseBody, Unit> { body ->
                    body.close()
                    Unit
                }
            }
            return null
        }
    }

    /**
     * 提供 SSE 客户端
     */
    @Provides
    @Singleton
    fun provideSseClient(
        @Named(SSE_OKHTTP) sseOkHttpClient: OkHttpClient,
        userPreferences: UserPreferences
    ): SseClient {
        return SseClient(sseOkHttpClient, userPreferences)
    }
    
    // ==================== API Services ====================
    
    /**
     * 提供认证 API Service
     */
    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }
    
    /**
     * 提供任务 API Service
     */
    @Provides
    @Singleton
    fun provideTaskApiService(retrofit: Retrofit): TaskApiService {
        return retrofit.create(TaskApiService::class.java)
    }
    
    /**
     * 提供夸克网盘 API Service
     */
    @Provides
    @Singleton
    fun provideQuarkPanApiService(retrofit: Retrofit): QuarkPanApiService {
        return retrofit.create(QuarkPanApiService::class.java)
    }
    
    /**
     * 提供 Alist 媒体库 API Service
     */
    @Provides
    @Singleton
    fun provideAlistApiService(retrofit: Retrofit): AlistApiService {
        return retrofit.create(AlistApiService::class.java)
    }
    
    /**
     * 提供 AI API Service
     */
    @Provides
    @Singleton
    fun provideAiApiService(retrofit: Retrofit): AiApiService {
        return retrofit.create(AiApiService::class.java)
    }
}