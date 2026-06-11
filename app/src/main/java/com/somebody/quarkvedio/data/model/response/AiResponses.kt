package com.somebody.quarkvedio.data.model.response

import kotlinx.serialization.Serializable

/**
 * AI 智能排序响应数据
 * POST /api/library/comprehensive-ai-sort
 */
@Serializable
data class AiSortData(
    val analysis: String? = null,
    val sortingRules: List<SortingRule>? = null
)

/**
 * 排序规则
 */
@Serializable
data class SortingRule(
    val pattern: String? = null,
    val priority: Int? = null,
    val description: String? = null
)