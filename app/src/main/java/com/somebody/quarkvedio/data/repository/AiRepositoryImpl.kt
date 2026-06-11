package com.somebody.quarkvedio.data.repository

import com.somebody.quarkvedio.data.api.AiApiService
import com.somebody.quarkvedio.data.model.request.AiSortRequest
import com.somebody.quarkvedio.data.model.response.AiSortData
import com.somebody.quarkvedio.data.model.response.SortingRule
import com.somebody.quarkvedio.domain.repository.AiRepository
import com.somebody.quarkvedio.domain.repository.AiSortResult
import com.somebody.quarkvedio.domain.repository.SortingRuleItem
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AI 辅助 Repository 实现类
 * 处理 AI 智能排序操作
 */
@Singleton
class AiRepositoryImpl @Inject constructor(
    private val aiApiService: AiApiService
) : AiRepository {
    
    override suspend fun aiSort(
        files: List<String>,
        path: String?
    ): NetworkResult<AiSortResult> {
        return try {
            val request = AiSortRequest(files = files, path = path)
            val response = aiApiService.aiSort(request)
            
            if (response.isSuccess()) {
                val data = response.data ?: return NetworkResult.Error("AI 排序数据为空")
                NetworkResult.Success(data.toDomainModel())
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "AI 排序请求失败")
        }
    }
    
    /**
     * DTO → Domain Model 映射扩展函数
     */
    private fun AiSortData.toDomainModel(): AiSortResult {
        return AiSortResult(
            analysis = this.analysis ?: "",
            sortingRules = this.sortingRules?.map { it.toDomainModel() } ?: emptyList()
        )
    }
    
    private fun SortingRule.toDomainModel(): SortingRuleItem {
        return SortingRuleItem(
            pattern = this.pattern ?: "",
            priority = this.priority ?: 0,
            description = this.description ?: ""
        )
    }
}