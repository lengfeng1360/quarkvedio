package com.somebody.quarkvedio.domain.usecase.library

import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.domain.repository.AlistRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 获取文件详情用例
 * 封装获取单个文件详细信息的逻辑
 */
class GetFsDetailUseCase @Inject constructor(
    private val alistRepository: AlistRepository
) {
    /**
     * 执行获取文件详情操作
     */
    suspend operator fun invoke(
        path: String,
        password: String? = null
    ): NetworkResult<VideoFile> {
        return alistRepository.getFsDetail(path, password)
    }
}