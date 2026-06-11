package com.somebody.quarkvedio.domain.usecase.auth

import com.somebody.quarkvedio.domain.repository.AuthRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 登录用例
 * 封装用户登录逻辑
 */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * 执行登录操作
     */
    suspend operator fun invoke(username: String, password: String): NetworkResult<Boolean> {
        return authRepository.login(username, password)
    }
}