package com.somebody.quarkvedio.domain.usecase.pan

import com.somebody.quarkvedio.domain.model.ShareInfo
import com.somebody.quarkvedio.domain.repository.QuarkPanRepository
import com.somebody.quarkvedio.util.NetworkResult
import kotlinx.serialization.json.JsonElement
import javax.inject.Inject

/**
 * 获取分享详情用例
 * 封装解析分享链接的逻辑
 */
class GetShareDetailUseCase @Inject constructor(
    private val quarkPanRepository: QuarkPanRepository
) {
    /**
     * 执行获取分享详情操作
     */
    suspend operator fun invoke(
        shareUrl: String,
        task: JsonElement? = null,
        magicRegex: JsonElement? = null
    ): NetworkResult<ShareInfo> {
        return quarkPanRepository.getShareDetail(shareUrl, task, magicRegex)
    }
}