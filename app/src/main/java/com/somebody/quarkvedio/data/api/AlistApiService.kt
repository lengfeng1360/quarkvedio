package com.somebody.quarkvedio.data.api

import com.somebody.quarkvedio.data.model.request.BatchDeleteRequest
import com.somebody.quarkvedio.data.model.request.FsGetRequest
import com.somebody.quarkvedio.data.model.request.FsListRequest
import com.somebody.quarkvedio.data.model.response.ApiResponse
import com.somebody.quarkvedio.data.model.response.DownloadUrlData
import com.somebody.quarkvedio.data.model.response.FsDetailData
import com.somebody.quarkvedio.data.model.response.FsListData
import com.somebody.quarkvedio.data.model.response.StorageInfoData
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Alist 媒体库 API 服务
 * 存储信息、文件列表、文件详情、下载链接、批量删除
 */
interface AlistApiService {
    
    /**
     * 获取存储信息
     * 获取 Alist 中挂载的 Quark 存储信息
     */
    @GET("/api/library/storage_info")
    suspend fun getStorageInfo(): ApiResponse<StorageInfoData>
    
    /**
     * 获取文件列表
     * 列出文件，支持直接查询夸克网盘数据并可选刷新 Alist 缓存
     * 
     * @param request 文件列表请求
     * @return ApiResponse<FsListData> 文件列表数据
     */
    @POST("/api/library/fs/list")
    suspend fun getFsList(@Body request: FsListRequest): ApiResponse<FsListData>
    
    /**
     * 获取文件信息
     * 获取单个文件的详细信息
     * 
     * @param request 文件详情请求
     * @return ApiResponse<FsDetailData> 文件详情数据
     */
    @POST("/api/library/fs/get")
    suspend fun getFsDetail(@Body request: FsGetRequest): ApiResponse<FsDetailData>
    
    /**
     * 获取下载链接
     * 获取文件的直链下载地址
     * 
     * @param path 文件路径
     * @return ApiResponse<DownloadUrlData> 下载链接数据
     */
    @GET("/api/library/fs/download")
    suspend fun getDownloadUrl(@Query("path") path: String): retrofit2.Response<ApiResponse<DownloadUrlData>>

    /**
     * 获取下载链接（POST 方式）
     *
     * @param path 文件路径
     * @return ApiResponse<DownloadUrlData> 下载链接数据
     */
    @POST("/api/library/fs/download")
    suspend fun getDownloadUrlPost(@Query("path") path: String): retrofit2.Response<ApiResponse<DownloadUrlData>>
    
    /**
     * 批量删除文件
     * 通过路径批量删除 Alist/夸克网盘中的文件
     * 
     * @param request 批量删除请求
     * @return ApiResponse<Unit> 操作结果
     */
    @POST("/api/library/fs/delete")
    suspend fun batchDelete(@Body request: BatchDeleteRequest): ApiResponse<Unit>
}