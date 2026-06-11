package com.somebody.quarkvedio.domain.usecase.auth

import com.somebody.quarkvedio.domain.repository.AuthRepository
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject

/**
 * 注册用例
 * 封装用户注册逻辑
 */
class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * 执行注册操作
     */
    suspend operator fun invoke(
        username: String,
        password: String,
        confirmPassword: String,
        inviteCode: String
    ): NetworkResult<Boolean> {
        return authRepository.register(username, password, confirmPassword, inviteCode)
    }
}