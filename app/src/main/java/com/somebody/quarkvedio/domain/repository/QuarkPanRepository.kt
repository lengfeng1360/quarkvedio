package com.somebody.quarkvedio.domain.repository

import com.somebody.quarkvedio.domain.model.ShareInfo
import com.somebody.quarkvedio.domain.model.SavePath
import com.somebody.quarkvedio.util.NetworkResult
import kotlinx.serialization.json.JsonElement

/**
 * 夸克网盘 Repository 接口
 * 定义网盘操作相关的业务方法
 */
interface QuarkPanRepository {
    
    /**
     * 获取分享详情
     * 解析分享链接，获取文件列表
     */
    suspend fun getShareDetail(
        shareUrl: String,
        task: JsonElement? = null,
        magicRegex: JsonElement? = null
    ): NetworkResult<ShareInfo>
    
    /**
     * 浏览网盘目录
     * 获取指定路径下的文件列表
     */
    suspend fun browseSavePath(
        path: String? = null,
        fid: String? = null
    ): NetworkResult<SavePath>
    
    /**
     * 转存文件（简单）
     */
    suspend fun transfer(
        fids: List<String>,
        fidTokens: List<String>,
        stoken: String,
        pwdId: String,
        savePath: String
    ): NetworkResult<Boolean>
    
    /**
     * 转存文件（保留目录结构）
     */
    suspend fun transferWithStructure(
        items: List<TransferItemParam>,
        stoken: String,
        pwdId: String,
        baseSavePath: String
    ): NetworkResult<Boolean>
    
    /**
     * 删除文件
     */
    suspend fun deleteFile(fid: String): NetworkResult<Boolean>
}

/**
 * 转存文件项参数（领域层使用）
 */
data class TransferItemParam(
    val fid: String,
    val fidToken: String,
    val relativePath: String? = null
)