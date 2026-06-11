package com.somebody.quarkvedio.ui.state

import com.somebody.quarkvedio.domain.model.SearchResult

/**
 * 搜索页面 UI 状态
 */
data class SearchUiState(
    val query: String = "",
    val deepSearch: Boolean = false,
    val searchResult: UiState<List<SearchResult>> = UiState.Idle,
    val isSearching: Boolean = false
)