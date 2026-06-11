package com.somebody.quarkvedio.domain.model

/**
 * 分享信息领域模型
 * 表示夸克网盘分享链接解析结果
 */
data class ShareInfo(
    val fileList: List<VideoFile>,
    val stoken: String,
    val pwdId: String,
    val paths: List<PathInfo> = emptyList()
)

/**
 * 路径信息领域模型
 */
data class PathInfo(
    val fid: String,
    val name: String,
    val path: String,
    val parentFid: String? = null
)