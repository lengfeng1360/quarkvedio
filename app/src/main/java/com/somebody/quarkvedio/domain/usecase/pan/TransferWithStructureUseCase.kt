package com.somebody.quarkvedio.domain.usecase.pan

import com.somebody.quarkvedio.domain.repository.QuarkPanRepository
import com.somebody.quarkvedio.domain.repository.TransferItemParam
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 转存文件用例（保留目录结构）
 * 封装将分享文件转存到网盘并保持层级结构的逻辑
 */
class TransferWithStructureUseCase @Inject constructor(
    private val quarkPanRepository: QuarkPanRepository
) {
    /**
     * 执行保留目录结构的转存操作
     */
    suspend operator fun invoke(
        items: List<TransferItemParam>,
        stoken: String,
        pwdId: String,
        baseSavePath: String
    ): NetworkResult<Boolean> {
        return quarkPanRepository.transferWithStructure(items, stoken, pwdId, baseSavePath)
    }
}