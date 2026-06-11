package com.somebody.quarkvedio.data.api

import com.somebody.quarkvedio.data.model.dto.SavePathData
import com.somebody.quarkvedio.data.model.dto.ShareDetailData
import com.somebody.quarkvedio.data.model.request.DeleteFileRequest
import com.somebody.quarkvedio.data.model.request.ShareDetailRequest
import com.somebody.quarkvedio.data.model.request.TransferRequest
import com.somebody.quarkvedio.data.model.request.TransferStructureRequest
import com.somebody.quarkvedio.data.model.response.ApiResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 夸克网盘 API 服务
 * 分享详情、保存路径浏览、文件转存、删除文件
 */
interface QuarkPanApiService {
    
    /**
     * 获取分享详情
     * 解析分享链接，获取文件列表及 stoken
     * 
     * @param request 分享详情请求
     * @return ApiResponse<ShareDetailData> 分享详情数据
     */
    @POST("/get_share_detail")
    suspend fun getShareDetail(@Body request: ShareDetailRequest): ApiResponse<ShareDetailData>
    
    /**
     * 浏览网盘目录
     * 获取用户网盘指定路径下的文件列表
     * 
     * @param path 浏览路径
     * @param fid 文件夹ID（若未传 path 则使用此ID）
     * @return ApiResponse<SavePathData> 保存路径数据
     */
    @GET("/get_savepath_detail")
    suspend fun browseSavePath(
        @Query("path") path: String? = null,
        @Query("fid") fid: String? = null
    ): ApiResponse<SavePathData>
    
    /**
     * 转存文件（简单）
     * 将分享文件的选定内容转存到网盘
     * 
     * @param request 转存请求
     * @return ApiResponse<Unit> 操作结果
     */
    @POST("/api/transfer")
    suspend fun transfer(@Body request: TransferRequest): ApiResponse<Unit>
    
    /**
     * 转存文件（保留目录结构）
     * 转存文件并保持原有的层级结构
     * 
     * @param request 转存请求
     * @return ApiResponse<Unit> 操作结果
     */
    @POST("/api/transfer_with_structure")
    suspend fun transferWithStructure(@Body request: TransferStructureRequest): ApiResponse<Unit>
    
    /**
     * 删除文件
     * 删除网盘中的单个文件
     * 
     * @param request 删除请求
     * @return ApiResponse<Unit> 操作结果
     */
    @POST("/delete_file")
    suspend fun deleteFile(@Body request: DeleteFileRequest): ApiResponse<Unit>
}