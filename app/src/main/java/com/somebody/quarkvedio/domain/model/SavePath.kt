package com.somebody.quarkvedio.domain.model

/**
 * 保存路径领域模型
 * 表示网盘目录浏览结果
 */
data class SavePath(
    val fileList: List<VideoFile>,
    val paths: List<PathInfo> = emptyList()
)