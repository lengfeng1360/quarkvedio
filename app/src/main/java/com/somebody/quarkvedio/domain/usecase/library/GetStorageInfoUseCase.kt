package com.somebody.quarkvedio.domain.usecase.library

import com.somebody.quarkvedio.domain.repository.AlistRepository
import com.somebody.quarkvedio.domain.repository.StorageInfo
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 获取存储信息用例
 * 封装调用 Alist API 获取存储详情的逻辑
 */
class GetStorageInfoUseCase @Inject constructor(
    private val alistRepository: AlistRepository
) {
    /**
     * 执行获取存储信息操作
     */
    suspend operator fun invoke(): NetworkResult<StorageInfo> {
        return alistRepository.getStorageInfo()
    }
}
