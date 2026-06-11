package com.somebody.quarkvedio.data.api

import com.somebody.quarkvedio.data.model.request.AddTaskRequest
import com.somebody.quarkvedio.data.model.response.ApiResponse
import com.somebody.quarkvedio.data.model.dto.SuggestionDto
import com.somebody.quarkvedio.data.model.dto.TaskDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 任务 API 服务
 * 添加任务、资源搜索
 * 注意：运行任务使用 SSE，不走 Retrofit，使用 SseClient
 */
interface TaskApiService {
    
    /**
     * 添加任务
     * 
     * @param request 添加任务请求
     * @return ApiResponse<TaskDto> 任务详情
     */
    @POST("/api/add_task")
    suspend fun addTask(@Body request: AddTaskRequest): ApiResponse<TaskDto>
    
    /**
     * 获取任务建议（资源搜索）
     * 聚合搜索网络资源
     * 
     * @param query 搜索关键词
     * @param deepSearch 深度搜索标识 ("1" 为开启)
     * @return ApiResponse<List<SuggestionDto>> 搜索结果列表
     */
    @GET("/task_suggestions")
    suspend fun searchResource(
        @Query("q") query: String,
        @Query("d") deepSearch: String? = null
    ): ApiResponse<List<SuggestionDto>>
}