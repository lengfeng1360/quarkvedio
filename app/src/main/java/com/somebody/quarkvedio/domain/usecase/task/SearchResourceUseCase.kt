package com.somebody.quarkvedio.domain.usecase.task

import com.somebody.quarkvedio.domain.model.SearchResult
import com.somebody.quarkvedio.domain.repository.TaskRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 搜索资源用例
 * 封装聚合搜索网络资源的逻辑
 */
class SearchResourceUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    /**
     * 执行搜索资源操作
     */
    suspend operator fun invoke(
        query: String,
        deepSearch: Boolean = false
    ): NetworkResult<List<SearchResult>> {
        return taskRepository.searchResource(query, deepSearch)
    }
}