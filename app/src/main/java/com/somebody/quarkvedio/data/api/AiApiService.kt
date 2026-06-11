package com.somebody.quarkvedio.data.api

import com.somebody.quarkvedio.data.model.request.AiSortRequest
import com.somebody.quarkvedio.data.model.response.ApiResponse
import com.somebody.quarkvedio.data.model.response.AiSortData
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * AI 辅助 API 服务
 * AI 智能排序
 */
interface AiApiService {
    
    /**
     * AI 智能排序
     * 根据文件名列表调用 AI 生成排序规则
     * 
     * @param request AI 排序请求
     * @return ApiResponse<AiSortData> 排序结果
     */
    @POST("/api/library/comprehensive-ai-sort")
    suspend fun aiSort(@Body request: AiSortRequest): ApiResponse<AiSortData>
}