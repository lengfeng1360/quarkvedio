package com.somebody.quarkvedio.data.model.response

import kotlinx.serialization.Serializable

/**
 * 存储信息响应数据
 * GET /api/library/storage_info
 */
@Serializable
data class StorageInfoData(
    val storage: StorageDetail? = null
)

/**
 * 存储详情
 */
@Serializable
data class StorageDetail(
    val id: Int? = null,
    val driver: String? = null,
    val mount_path: String? = null,
    val cache_expiration: Int? = null,
    val status: String? = null
)

/**
 * 文件列表响应数据
 * POST /api/library/fs/list
 */
@Serializable
data class FsListData(
    val content: List<FsContentDto>? = null,
    val total: Int? = null,
    val provider: String? = null
)

/**
 * 文件系统内容项
 */
@Serializable
data class FsContentDto(
    val name: String? = null,
    val path: String? = null,
    val raw_fid: String? = null,
    val size: Long? = null,
    val is_dir: Boolean = false,
    val modified: String? = null,
    val created: String? = null,
    val thumb: String? = null,
    val sign: String? = null,
    val type: Int? = null
)

/**
 * 文件详情响应数据
 * POST /api/library/fs/get
 */
@Serializable
data class FsDetailData(
    val name: String? = null,
    val path: String? = null,
    val size: Long? = null,
    val is_dir: Boolean = false,
    val modified: String? = null,
    val created: String? = null,
    val thumbnail: String? = null,
    val raw_url: String? = null,
    val sign: String? = null
)

/**
 * 下载链接响应数据
 * GET/POST /api/library/fs/download
 */
@Serializable
data class DownloadUrlData(
    val download_url: String? = null
)