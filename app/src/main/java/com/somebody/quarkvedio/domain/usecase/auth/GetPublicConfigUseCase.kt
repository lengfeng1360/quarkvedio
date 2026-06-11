package com.somebody.quarkvedio.domain.usecase.auth

import com.somebody.quarkvedio.domain.model.PublicConfig
import com.somebody.quarkvedio.domain.repository.AuthRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 获取公共配置用例
 * 封装获取服务端基础配置的逻辑
 */
class GetPublicConfigUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * 执行获取公共配置操作
     */
    suspend operator fun invoke(): NetworkResult<PublicConfig> {
        return authRepository.getPublicConfig()
    }
}