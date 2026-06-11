package com.somebody.quarkvedio.data.repository

import com.somebody.quarkvedio.data.api.AlistApiService
import com.somebody.quarkvedio.data.model.request.BatchDeleteRequest
import com.somebody.quarkvedio.data.model.request.FsGetRequest
import com.somebody.quarkvedio.data.model.request.FsListRequest
import com.somebody.quarkvedio.data.model.response.FsContentDto
import com.somebody.quarkvedio.data.model.response.FsDetailData
import com.somebody.quarkvedio.data.model.response.FsListData
import com.somebody.quarkvedio.data.model.response.StorageDetail
import com.somebody.quarkvedio.data.model.response.StorageInfoData
import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.domain.repository.AlistRepository
import com.somebody.quarkvedio.domain.repository.FsListResult
import com.somebody.quarkvedio.domain.repository.StorageInfo
import com.somebody.quarkvedio.util.NetworkResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Alist 媒体库 Repository 实现类
 * 处理文件列表、文件详情、下载链接、批量删除等操作
 */
@Singleton
class AlistRepositoryImpl @Inject constructor(
    private val alistApiService: AlistApiService
) : AlistRepository {
    
    override suspend fun getStorageInfo(): NetworkResult<StorageInfo> {
        return try {
            val response = alistApiService.getStorageInfo()
            
            if (response.isSuccess()) {
                val data = response.data ?: return NetworkResult.Error("存储信息数据为空")
                val detail = data.storage ?: return NetworkResult.Error("存储详情为空")
                NetworkResult.Success(detail.toDomainModel())
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "获取存储信息失败")
        }
    }
    
    override suspend fun getFsList(
        path: String,
        refresh: Boolean
    ): NetworkResult<FsListResult> {
        return try {
            val request = FsListRequest(path = path, refresh = refresh)
            val response = alistApiService.getFsList(request)
            
            if (response.isSuccess()) {
                val data = response.data ?: return NetworkResult.Error("文件列表数据为空")
                NetworkResult.Success(data.toDomainModel(parentPath = path))
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "获取文件列表失败")
        }
    }
    
    override suspend fun getFsDetail(
        path: String,
        password: String?
    ): NetworkResult<VideoFile> {
        return try {
            val request = FsGetRequest(path = path, password = password)
            val response = alistApiService.getFsDetail(request)
            
            if (response.isSuccess()) {
                val data = response.data ?: return NetworkResult.Error("文件详情数据为空")
                NetworkResult.Success(data.toDomainModel())
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "获取文件详情失败")
        }
    }
    
    override suspend fun getDownloadUrl(path: String): NetworkResult<String> {
        return try {
            val response = alistApiService.getDownloadUrl(path)

            val result = if (response.isSuccessful) {
                response.body()
            } else if (response.code() == 405) {
                // GET 不允许时回退 POST
                val postResponse = alistApiService.getDownloadUrlPost(path)
                postResponse.body()
            } else {
                return NetworkResult.Error("HTTP ${response.code()}: 获取下载链接失败")
            }

            if (result != null && result.isSuccess()) {
                val data = result.data ?: return NetworkResult.Error("下载链接数据为空")
                val downloadUrl = data.download_url ?: return NetworkResult.Error("下载链接为空")
                NetworkResult.Success(downloadUrl)
            } else {
                NetworkResult.Error(result?.getErrorMessage() ?: "获取下载链接失败")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "获取下载链接失败")
        }
    }
    
    override suspend fun batchDelete(paths: List<String>): NetworkResult<Boolean> {
        return try {
            val request = BatchDeleteRequest(paths = paths)
            val response = alistApiService.batchDelete(request)
            
            if (response.success) {
                NetworkResult.Success(true)
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "批量删除失败")
        }
    }
    
    /**
     * DTO → Domain Model 映射扩展函数
     */
    private fun StorageDetail.toDomainModel(): StorageInfo {
        return StorageInfo(
            id = this.id ?: 0,
            driver = this.driver ?: "",
            mountPath = this.mount_path ?: "",
            cacheExpiration = this.cache_expiration ?: 0,
            status = this.status ?: ""
        )
    }
    
    private fun FsListData.toDomainModel(parentPath: String = "/"): FsListResult {
        return FsListResult(
            content = this.content?.map { it.toDomainModel(parentPath) } ?: emptyList(),
            total = this.total ?: 0,
            provider = this.provider ?: ""
        )
    }

    private fun FsContentDto.toDomainModel(parentPath: String = "/"): VideoFile {
        // API 不返回 path 字段，需要从父路径 + 名称拼接
        val itemPath = if (parentPath.endsWith("/")) {
            "$parentPath${this.name ?: ""}"
        } else {
            "$parentPath/${this.name ?: ""}"
        }
        return VideoFile(
            name = this.name ?: "",
            path = this.path ?: itemPath,
            size = this.size ?: 0,
            isDir = this.is_dir,
            modified = this.modified,
            created = this.created,
            thumbnail = this.thumb,
            type = this.type,
            fid = this.raw_fid
        )
    }
    
    private fun FsDetailData.toDomainModel(): VideoFile {
        return VideoFile(
            name = this.name ?: "",
            path = this.path ?: "",
            size = this.size ?: 0,
            isDir = this.is_dir,
            modified = this.modified,
            created = this.created,
            thumbnail = this.thumbnail,
            downloadUrl = this.raw_url
        )
    }
}