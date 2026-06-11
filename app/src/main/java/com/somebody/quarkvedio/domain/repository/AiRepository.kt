package com.somebody.quarkvedio.domain.repository

import com.somebody.quarkvedio.util.NetworkResult

/**
 * AI 辅助 Repository 接口
 * 定义 AI 相关的业务方法
 */
interface AiRepository {
    
    /**
     * AI 智能排序
     * 根据文件名列表生成排序规则
     */
    suspend fun aiSort(
        files: List<String>,
        path: String? = null
    ): NetworkResult<AiSortResult>
}

/**
 * AI 排序结果领域模型
 */
data class AiSortResult(
    val analysis: String,
    val sortingRules: List<SortingRuleItem>
)

/**
 * 排序规则项领域模型
 */
data class SortingRuleItem(
    val pattern: String,
    val priority: Int,
    val description: String
)