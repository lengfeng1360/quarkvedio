package com.somebody.quarkvedio.data.network

import com.somebody.quarkvedio.data.local.UserPreferences
import com.somebody.quarkvedio.util.Constants
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SSE (Server-Sent Events) 事件数据类
 */
data class SseEvent(
    val data: String,
    val id: String? = null,
    val event: String? = null
)

/**
 * SSE 客户端
 * 用于处理 Server-Sent Events 流式响应
 * 主要用于任务运行的实时日志输出
 */
@Singleton
class SseClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val userPreferences: UserPreferences
) {
    /**
     * 执行 SSE 请求，返回事件流
     * 
     * @param url SSE 端点 URL
     * @param body 请求体（可选）
     * @return Flow<SseEvent> SSE 事件流
     */
    fun execute(
        url: String,
        body: String? = null
    ): Flow<SseEvent> = callbackFlow {
        val requestBuilder = Request.Builder()
            .url(url)
            .header("Accept", "text/event-stream")
            .header("Cache-Control", "no-cache")
        
        // 如果有请求体，创建 POST 请求
        val request = if (body != null) {
            requestBuilder
                .post(body.toRequestBody())
                .build()
        } else {
            requestBuilder.get().build()
        }
        
        val call = okHttpClient.newBuilder()
            .readTimeout(Constants.SSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
            .newCall(request)
        
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                close(e)
            }
            
            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    close(IOException("SSE 请求失败: ${response.code}"))
                    return
                }
                
                try {
                    val source = response.body?.source() ?: run {
                        close(IOException("响应体为空"))
                        return
                    }
                    
                    val currentData = StringBuilder()
                    
                    while (!source.exhausted()) {
                        val line = source.readUtf8Line() ?: continue
                        
                        when {
                            line.startsWith("data:") || line.startsWith("data: ") -> {
                                val data = line.removePrefix("data:").removePrefix(" ").trim()
                                currentData.append(data)
                            }
                            line.isEmpty() -> {
                                // 空行表示事件结束
                                if (currentData.isNotEmpty()) {
                                    val event = SseEvent(data = currentData.toString())
                                    trySend(event)
                                    currentData.clear()
                                }
                            }
                            line.startsWith("id:") -> {
                                // 事件 ID，暂不处理
                            }
                            line.startsWith("event:") -> {
                                // 事件类型，暂不处理
                            }
                            line.startsWith("retry:") -> {
                                // 重试时间，暂不处理
                            }
                            else -> {
                                // 其他内容作为数据的一部分
                                if (line.isNotBlank()) {
                                    currentData.append(line)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    close(e)
                } finally {
                    response.close()
                    close()
                }
            }
        })
        
        // 等待取消时取消请求
        awaitClose {
            call.cancel()
        }
    }
    
    /**
     * 运行任务并获取实时日志
     *
     * @param tasklist 任务列表（为空则运行所有任务）
     * @param quarkTest 是否启用测试模式
     * @return Flow<SseEvent> 日志事件流
     */
    suspend fun runTaskWithLog(
        tasklist: List<String> = emptyList(),
        quarkTest: Boolean = false
    ): Flow<SseEvent> {
        val baseUrl = userPreferences.baseUrl.first()
        val url = "$baseUrl${Constants.ApiPath.RUN_SCRIPT_NOW}"
        
        val body = if (tasklist.isEmpty() && !quarkTest) {
            null
        } else {
            buildString {
                append("{")
                val params = mutableListOf<String>()
                if (tasklist.isNotEmpty()) {
                    params.add("\"tasklist\":[${tasklist.joinToString(",") { "\"$it\"" }}]")
                }
                if (quarkTest) {
                    params.add("\"quark_test\":true")
                }
                append(params.joinToString(","))
                append("}")
            }
        }
        
        return execute(url, body)
    }
}