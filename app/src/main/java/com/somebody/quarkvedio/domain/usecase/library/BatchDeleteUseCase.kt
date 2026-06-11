package com.somebody.quarkvedio.domain.usecase.library

import com.somebody.quarkvedio.domain.repository.AlistRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 批量删除文件用例
 * 封装批量删除媒体库文件的逻辑
 */
class BatchDeleteUseCase @Inject constructor(
    private val alistRepository: AlistRepository
) {
    /**
     * 执行批量删除操作
     */
    suspend operator fun invoke(paths: List<String>): NetworkResult<Boolean> {
        return alistRepository.batchDelete(paths)
    }
}