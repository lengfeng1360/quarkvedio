package com.somebody.quarkvedio.data.repository

import com.somebody.quarkvedio.data.api.QuarkPanApiService
import com.somebody.quarkvedio.data.model.dto.FileItemDto
import com.somebody.quarkvedio.data.model.dto.PathInfoDto
import com.somebody.quarkvedio.data.model.dto.SavePathData
import com.somebody.quarkvedio.data.model.dto.ShareDetailData
import com.somebody.quarkvedio.data.model.request.DeleteFileRequest
import com.somebody.quarkvedio.data.model.request.ShareDetailRequest
import com.somebody.quarkvedio.data.model.request.TransferItem
import com.somebody.quarkvedio.data.model.request.TransferRequest
import com.somebody.quarkvedio.data.model.request.TransferStructureRequest
import com.somebody.quarkvedio.domain.model.PathInfo
import com.somebody.quarkvedio.domain.model.SavePath
import com.somebody.quarkvedio.domain.model.ShareInfo
import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.domain.repository.QuarkPanRepository
import com.somebody.quarkvedio.domain.repository.TransferItemParam
import com.somebody.quarkvedio.util.NetworkResult
import kotlinx.serialization.json.JsonElement
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 夸克网盘 Repository 实现类
 * 处理分享详情、网盘浏览、转存、删除等操作
 */
@Singleton
class QuarkPanRepositoryImpl @Inject constructor(
    private val quarkPanApiService: QuarkPanApiService
) : QuarkPanRepository {
    
    override suspend fun getShareDetail(
        shareUrl: String,
        task: JsonElement?,
        magicRegex: JsonElement?
    ): NetworkResult<ShareInfo> {
        return try {
            val request = ShareDetailRequest(
                shareurl = shareUrl,
                task = task,
                magic_regex = magicRegex
            )
            val response = quarkPanApiService.getShareDetail(request)
            
            if (response.isSuccess()) {
                val data = response.data ?: return NetworkResult.Error("分享详情数据为空")
                NetworkResult.Success(data.toDomainModel())
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "获取分享详情失败")
        }
    }
    
    override suspend fun browseSavePath(
        path: String?,
        fid: String?
    ): NetworkResult<SavePath> {
        return try {
            val response = quarkPanApiService.browseSavePath(path, fid)
            
            if (response.isSuccess()) {
                val data = response.data ?: return NetworkResult.Error("保存路径数据为空")
                NetworkResult.Success(data.toDomainModel())
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "浏览保存路径失败")
        }
    }
    
    override suspend fun transfer(
        fids: List<String>,
        fidTokens: List<String>,
        stoken: String,
        pwdId: String,
        savePath: String
    ): NetworkResult<Boolean> {
        return try {
            val request = TransferRequest(
                fids = fids,
                fid_tokens = fidTokens,
                stoken = stoken,
                pwd_id = pwdId,
                save_path = savePath
            )
            val response = quarkPanApiService.transfer(request)
            
            if (response.success) {
                NetworkResult.Success(true)
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "转存文件失败")
        }
    }
    
    override suspend fun transferWithStructure(
        items: List<TransferItemParam>,
        stoken: String,
        pwdId: String,
        baseSavePath: String
    ): NetworkResult<Boolean> {
        return try {
            val request = TransferStructureRequest(
                items = items.map { param ->
                    TransferItem(
                        fid = param.fid,
                        fid_token = param.fidToken,
                        relative_path = param.relativePath
                    )
                },
                stoken = stoken,
                pwd_id = pwdId,
                base_save_path = baseSavePath
            )
            val response = quarkPanApiService.transferWithStructure(request)
            
            if (response.success) {
                NetworkResult.Success(true)
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "转存文件（保留结构）失败")
        }
    }
    
    override suspend fun deleteFile(fid: String): NetworkResult<Boolean> {
        return try {
            val request = DeleteFileRequest(fid = fid)
            val response = quarkPanApiService.deleteFile(request)
            
            if (response.success) {
                NetworkResult.Success(true)
            } else {
                NetworkResult.Error(response.getErrorMessage())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "删除文件失败")
        }
    }
    
    /**
     * DTO → Domain Model 映射扩展函数
     */
    private fun ShareDetailData.toDomainModel(): ShareInfo {
        return ShareInfo(
            fileList = this.list?.map { it.toDomainModel() } ?: emptyList(),
            stoken = this.stoken ?: "",
            pwdId = this.pwd_id ?: "",
            paths = this.paths?.map { it.toDomainModel() } ?: emptyList()
        )
    }
    
    private fun SavePathData.toDomainModel(): SavePath {
        return SavePath(
            fileList = this.list?.map { it.toDomainModel() } ?: emptyList(),
            paths = this.paths?.map { it.toDomainModel() } ?: emptyList()
        )
    }
    
    private fun FileItemDto.toDomainModel(): VideoFile {
        return VideoFile(
            name = this.file_name ?: "",
            path = this.path ?: "",
            size = this.size ?: 0,
            isDir = this.isDirectory(),
            modified = this.updatedAtString(),
            created = this.createdAtString(),
            thumbnail = this.thumbnail,
            duration = this.duration,
            fid = this.fid,
            fileType = this.fileTypeString(),
            shareFidToken = this.share_fid_token,
            pdirFid = this.pdir_fid
        )
    }
    
    private fun PathInfoDto.toDomainModel(): PathInfo {
        return PathInfo(
            fid = this.fid ?: "",
            name = this.name ?: "",
            path = this.path ?: "",
            parentFid = this.parent_fid
        )
    }
}