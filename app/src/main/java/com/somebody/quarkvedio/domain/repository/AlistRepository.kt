package com.somebody.quarkvedio.domain.repository

import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.util.NetworkResult

/**
 * Alist 媒体库 Repository 接口
 * 定义媒体库浏览相关的业务方法
 */
interface AlistRepository {
    
    /**
     * 获取存储信息
     */
    suspend fun getStorageInfo(): NetworkResult<StorageInfo>
    
    /**
     * 获取文件列表
     */
    suspend fun getFsList(
        path: String,
        refresh: Boolean = false
    ): NetworkResult<FsListResult>
    
    /**
     * 获取文件详情
     */
    suspend fun getFsDetail(
        path: String,
        password: String? = null
    ): NetworkResult<VideoFile>
    
    /**
     * 获取下载链接
     */
    suspend fun getDownloadUrl(path: String): NetworkResult<String>
    
    /**
     * 批量删除文件
     */
    suspend fun batchDelete(paths: List<String>): NetworkResult<Boolean>
}

/**
 * 存储信息领域模型
 */
data class StorageInfo(
    val id: Int,
    val driver: String,
    val mountPath: String,
    val cacheExpiration: Int,
    val status: String
)

/**
 * 文件列表结果领域模型
 */
data class FsListResult(
    val content: List<VideoFile>,
    val total: Int,
    val provider: String
)