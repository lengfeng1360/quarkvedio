package com.somebody.quarkvedio.domain.usecase.auth

import com.somebody.quarkvedio.domain.repository.AuthRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 退出登录用例
 * 封装退出登录逻辑
 */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * 执行退出登录操作
     */
    suspend operator fun invoke(): NetworkResult<Boolean> {
        return authRepository.logout()
    }
}