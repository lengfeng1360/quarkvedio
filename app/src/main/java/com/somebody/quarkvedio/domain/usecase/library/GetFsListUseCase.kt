package com.somebody.quarkvedio.domain.usecase.library

import com.somebody.quarkvedio.domain.repository.AlistRepository
import com.somebody.quarkvedio.domain.repository.FsListResult
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 获取文件列表用例
 * 封装获取媒体库目录文件列表的逻辑
 */
class GetFsListUseCase @Inject constructor(
    private val alistRepository: AlistRepository
) {
    /**
     * 执行获取文件列表操作
     */
    suspend operator fun invoke(
        path: String,
        refresh: Boolean = false
    ): NetworkResult<FsListResult> {
        return alistRepository.getFsList(path, refresh)
    }
}