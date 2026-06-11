package com.somebody.quarkvedio.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/**
 * Kotlin 扩展函数集合
 */

/**
 * Flow 转 NetworkResult 的便捷扩展
 * 自动处理 Loading 状态
 */
fun <T> Flow<T>.asNetworkResult(): Flow<NetworkResult<T>> {
    return this
        .map { NetworkResult.Success(it) as NetworkResult<T> }
        .onStart { emit(NetworkResult.Loading) }
        .catch { e -> 
            emit(NetworkResult.Error(e.message ?: "未知错误", exception = e)) 
        }
}

/**
 * 字符串扩展：判断是否为有效的 URL
 */
fun String.isValidUrl(): Boolean {
    return try {
        val url = android.net.Uri.parse(this)
        url.scheme?.isNotEmpty() == true && url.host?.isNotEmpty() == true
    } catch (e: Exception) {
        false
    }
}

/**
 * 字符串扩展：判断是否为夸克网盘分享链接
 */
fun String.isQuarkShareUrl(): Boolean {
    return contains("pan.quark.cn") && contains("/s/")
}

/**
 * 字符串扩展：从夸克分享链接提取分享 ID
 */
fun String.extractShareId(): String? {
    val regex = "/s/([a-zA-Z0-9]+)".toRegex()
    return regex.find(this)?.groupValues?.getOrNull(1)
}

/**
 * 格式化文件大小
 */
fun Long.formatFileSize(): String {
    return when {
        this < 1024 -> "$this B"
        this < 1024 * 1024 -> String.format("%.2f KB", this / 1024.0)
        this < 1024 * 1024 * 1024 -> String.format("%.2f MB", this / (1024.0 * 1024))
        else -> String.format("%.2f GB", this / (1024.0 * 1024 * 1024))
    }
}

/**
 * 格式化时长（毫秒转 时:分:秒）
 */
fun Long.formatDuration(): String {
    val seconds = (this / 1000) % 60
    val minutes = (this / (1000 * 60)) % 60
    val hours = this / (1000 * 60 * 60)
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}

/**
 * 安全执行代码块，返回 null 而非抛出异常
 */
inline fun <T> runCatchingOrNull(block: () -> T): T? {
    return try {
        block()
    } catch (e: Exception) {
        null
    }
}