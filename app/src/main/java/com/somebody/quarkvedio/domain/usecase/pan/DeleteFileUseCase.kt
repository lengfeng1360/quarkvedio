package com.somebody.quarkvedio.domain.usecase.pan

import com.somebody.quarkvedio.domain.repository.QuarkPanRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 删除文件用例
 * 封装删除网盘文件的逻辑
 */
class DeleteFileUseCase @Inject constructor(
    private val quarkPanRepository: QuarkPanRepository
) {
    /**
     * 执行删除文件操作
     */
    suspend operator fun invoke(fid: String): NetworkResult<Boolean> {
        return quarkPanRepository.deleteFile(fid)
    }
}