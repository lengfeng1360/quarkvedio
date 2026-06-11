package com.somebody.quarkvedio.domain.usecase.library

import com.somebody.quarkvedio.domain.repository.AlistRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 获取下载链接用例
 * 封装获取文件直链下载地址的逻辑
 */
class GetDownloadUrlUseCase @Inject constructor(
    private val alistRepository: AlistRepository
) {
    /**
     * 执行获取下载链接操作
     */
    suspend operator fun invoke(path: String): NetworkResult<String> {
        return alistRepository.getDownloadUrl(path)
    }
}