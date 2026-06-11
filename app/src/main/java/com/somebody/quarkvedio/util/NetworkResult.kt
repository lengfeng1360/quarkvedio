package com.somebody.quarkvedio.util

/**
 * 网络请求结果封装
 * 用于统一处理网络请求的成功、失败、加载状态
 */
sealed class NetworkResult<out T> {
    
    /**
     * 成功状态
     * @param data 返回的数据
     */
    data class Success<T>(val data: T) : NetworkResult<T>()
    
    /**
     * 错误状态
     * @param message 错误信息
     * @param code 错误码（可选）
     */
    data class Error(
        val message: String,
        val code: Int? = null,
        val exception: Throwable? = null
    ) : NetworkResult<Nothing>()
    
    /**
     * 加载中状态
     */
    data object Loading : NetworkResult<Nothing>()
    
    /**
     * 判断是否成功
     */
    val isSuccess: Boolean
        get() = this is Success
    
    /**
     * 判断是否加载中
     */
    val isLoading: Boolean
        get() = this is Loading
    
    /**
     * 判断是否错误
     */
    val isError: Boolean
        get() = this is Error
    
    /**
     * 获取数据（如果成功），否则返回 null
     */
    fun getOrNull(): T? {
        return when (this) {
            is Success -> data
            else -> null
        }
    }
    
    /**
     * 获取错误信息（如果失败），否则返回 null
     */
    fun errorOrNull(): String? {
        return when (this) {
            is Error -> message
            else -> null
        }
    }
    
    /**
     * 映射数据到新类型
     */
    inline fun <R> map(transform: (T) -> R): NetworkResult<R> {
        return when (this) {
            is Success -> Success(transform(data))
            is Error -> Error(message, code, exception)
            is Loading -> Loading
        }
    }
    
    /**
     * 成功时执行操作
     */
    inline fun onSuccess(action: (T) -> Unit): NetworkResult<T> {
        if (this is Success) {
            action(data)
        }
        return this
    }
    
    /**
     * 失败时执行操作
     */
    inline fun onError(action: (String, Int?, Throwable?) -> Unit): NetworkResult<T> {
        if (this is Error) {
            action(message, code, exception)
        }
        return this
    }
    
    /**
     * 加载中时执行操作
     */
    inline fun onLoading(action: () -> Unit): NetworkResult<T> {
        if (this is Loading) {
            action()
        }
        return this
    }
    
    companion object {
        /**
         * 创建成功结果
         */
        fun <T> success(data: T): NetworkResult<T> = Success(data)
        
        /**
         * 创建错误结果
         */
        fun error(message: String, code: Int? = null, exception: Throwable? = null): NetworkResult<Nothing> = 
            Error(message, code, exception)
        
        /**
         * 创建加载中结果
         */
        fun loading(): NetworkResult<Nothing> = Loading
    }
}