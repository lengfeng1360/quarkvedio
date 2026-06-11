package com.somebody.quarkvedio.domain.usecase.ai

import com.somebody.quarkvedio.domain.repository.AiRepository
import com.somebody.quarkvedio.domain.repository.AiSortResult
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * AI 智能排序用例
 * 封装调用 AI 对文件名进行排序的逻辑
 */
class AiSortUseCase @Inject constructor(
    private val aiRepository: AiRepository
) {
    /**
     * 执行 AI 排序操作
     */
    suspend operator fun invoke(
        files: List<String>,
        path: String? = null
    ): NetworkResult<AiSortResult> {
        return aiRepository.aiSort(files, path)
    }
}