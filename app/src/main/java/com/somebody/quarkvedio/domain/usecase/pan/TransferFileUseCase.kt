package com.somebody.quarkvedio.domain.usecase.pan

import com.somebody.quarkvedio.domain.repository.QuarkPanRepository
import com.somebody.quarkvedio.domain.repository.TransferItemParam
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 转存文件用例（简单）
 * 封装将分享文件转存到网盘的逻辑
 */
class TransferFileUseCase @Inject constructor(
    private val quarkPanRepository: QuarkPanRepository
) {
    /**
     * 执行简单转存操作
     */
    suspend operator fun invoke(
        fids: List<String>,
        fidTokens: List<String>,
        stoken: String,
        pwdId: String,
        savePath: String
    ): NetworkResult<Boolean> {
        return quarkPanRepository.transfer(fids, fidTokens, stoken, pwdId, savePath)
    }
}