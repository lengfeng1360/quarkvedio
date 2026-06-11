package com.somebody.quarkvedio.domain.usecase.pan

import com.somebody.quarkvedio.domain.model.SavePath
import com.somebody.quarkvedio.domain.repository.QuarkPanRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 浏览保存路径用例
 * 封装浏览网盘目录的逻辑
 */
class BrowseSavePathUseCase @Inject constructor(
    private val quarkPanRepository: QuarkPanRepository
) {
    /**
     * 执行浏览保存路径操作
     */
    suspend operator fun invoke(
        path: String? = null,
        fid: String? = null
    ): NetworkResult<SavePath> {
        return quarkPanRepository.browseSavePath(path, fid)
    }
}