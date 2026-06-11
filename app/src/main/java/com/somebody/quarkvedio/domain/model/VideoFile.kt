package com.somebody.quarkvedio.domain.model

/**
 * 视频文件领域模型
 * 表示媒体库中的文件/文件夹项
 */
data class VideoFile(
    val name: String,
    val path: String,
    val size: Long = 0,
    val isDir: Boolean = false,
    val modified: String? = null,
    val created: String? = null,
    val thumbnail: String? = null,
    val downloadUrl: String? = null,
    val duration: Long? = null,
    val type: Int? = null,
    val fid: String? = null,
    val fileType: String? = null,
    val shareFidToken: String? = null,
    val pdirFid: String? = null
)