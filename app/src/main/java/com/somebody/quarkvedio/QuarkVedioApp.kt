package com.somebody.quarkvedio

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application 入口类
 * Hilt 依赖注入的入口点
 */
@HiltAndroidApp
class QuarkVedioApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // 应用初始化逻辑
    }
}