package com.somebody.quarkvedio.di

import android.content.Context
import com.somebody.quarkvedio.data.local.CookieStore
import com.somebody.quarkvedio.data.local.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * DataStore 依赖注入模块
 * 提供 DataStore 相关实例
 */
@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    
    /**
     * 提供 UserPreferences 实例
     */
    @Provides
    @Singleton
    fun provideUserPreferences(
        @ApplicationContext context: Context
    ): UserPreferences {
        return UserPreferences(context)
    }
    
    /**
     * 提供 CookieStore 实例
     */
    @Provides
    @Singleton
    fun provideCookieStore(
        @ApplicationContext context: Context
    ): CookieStore {
        return CookieStore(context)
    }
}