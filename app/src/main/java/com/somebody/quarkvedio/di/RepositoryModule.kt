package com.somebody.quarkvedio.di

import com.somebody.quarkvedio.data.repository.AiRepositoryImpl
import com.somebody.quarkvedio.data.repository.AlistRepositoryImpl
import com.somebody.quarkvedio.data.repository.AuthRepositoryImpl
import com.somebody.quarkvedio.data.repository.QuarkPanRepositoryImpl
import com.somebody.quarkvedio.data.repository.TaskRepositoryImpl
import com.somebody.quarkvedio.domain.repository.AiRepository
import com.somebody.quarkvedio.domain.repository.AlistRepository
import com.somebody.quarkvedio.domain.repository.AuthRepository
import com.somebody.quarkvedio.domain.repository.QuarkPanRepository
import com.somebody.quarkvedio.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository 依赖注入模块
 * 使用 @Binds 将 Repository 接口绑定到实现类
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
    
    @Binds
    @Singleton
    abstract fun bindTaskRepository(
        impl: TaskRepositoryImpl
    ): TaskRepository
    
    @Binds
    @Singleton
    abstract fun bindQuarkPanRepository(
        impl: QuarkPanRepositoryImpl
    ): QuarkPanRepository
    
    @Binds
    @Singleton
    abstract fun bindAlistRepository(
        impl: AlistRepositoryImpl
    ): AlistRepository
    
    @Binds
    @Singleton
    abstract fun bindAiRepository(
        impl: AiRepositoryImpl
    ): AiRepository
}