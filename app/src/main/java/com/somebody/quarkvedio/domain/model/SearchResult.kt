package com.somebody.quarkvedio.domain.model

/**
 * 搜索结果领域模型
 * 表示资源搜索返回的单条结果
 */
data class SearchResult(
    val shareUrl: String,
    val datetime: String? = null,
    val title: String? = null,
    val description: String? = null,
    val size: String? = null,
    val source: String? = null,
    val channel: String? = null
)