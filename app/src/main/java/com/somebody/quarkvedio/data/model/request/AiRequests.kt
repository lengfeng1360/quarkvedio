package com.somebody.quarkvedio.data.model.request

import kotlinx.serialization.Serializable

/**
 * AI 智能排序请求
 * POST /api/library/comprehensive-ai-sort
 */
@Serializable
data class AiSortRequest(
    val files: List<String>,
    val path: String? = null
)