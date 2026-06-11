package com.somebody.quarkvedio.ui.screen.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somebody.quarkvedio.data.network.SseClient
import com.somebody.quarkvedio.domain.model.SearchResult
import com.somebody.quarkvedio.domain.usecase.task.SearchResourceUseCase
import com.somebody.quarkvedio.ui.state.SearchUiState
import com.somebody.quarkvedio.ui.state.UiState
import com.somebody.quarkvedio.util.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchResourceUseCase: SearchResourceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }

    // 独立的 OkHttpClient 用于外部 API（不经过 BaseUrlInterceptor）
    private val externalClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val PANSOU_SERVER = "https://so.252035.xyz"
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun toggleDeepSearch() {
        _uiState.update { it.copy(deepSearch = !it.deepSearch) }
    }

    fun search() {
        val currentState = _uiState.value
        if (currentState.query.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, searchResult = UiState.Loading) }

            // 并行发起两个搜索请求
            val serverDeferred = async(Dispatchers.IO) {
                try {
                    searchResourceUseCase(currentState.query, currentState.deepSearch)
                } catch (e: Exception) {
                    NetworkResult.Error("服务器搜索失败: ${e.message}")
                }
            }

            val pansouDeferred = async(Dispatchers.IO) {
                try {
                    searchPanSou(currentState.query)
                } catch (e: Exception) {
                    emptyList()
                }
            }

            val serverResult = serverDeferred.await()
            val pansouResults = pansouDeferred.await()

            // 合并结果，去重
            val allResults = mutableListOf<SearchResult>()
            val seenUrls = mutableSetOf<String>()

            // 服务器结果优先
            if (serverResult is NetworkResult.Success) {
                for (item in serverResult.data) {
                    if (item.shareUrl.isNotBlank() && seenUrls.add(item.shareUrl)) {
                        allResults.add(item)
                    }
                }
            }

            // PanSou 结果补充
            for (item in pansouResults) {
                if (item.shareUrl.isNotBlank() && seenUrls.add(item.shareUrl)) {
                    allResults.add(item)
                }
            }

            // 按日期降序排序
            allResults.sortByDescending { it.datetime ?: "" }

            _uiState.update {
                it.copy(
                    searchResult = if (allResults.isEmpty() && serverResult is NetworkResult.Error) {
                        UiState.Error(serverResult.message)
                    } else {
                        UiState.Success(allResults)
                    },
                    isSearching = false
                )
            }
        }
    }

    fun clearSearch() {
        _uiState.update { SearchUiState() }
    }

    /**
     * 调用 PanSou 外部搜索 API
     */
    private suspend fun searchPanSou(query: String): List<SearchResult> {
        return withContext(Dispatchers.IO) {
            val url = "$PANSOU_SERVER/api/search?kw=$query&cloud_types=[\"quark\"]&res=merge&refresh=false&src=all"
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .get()
                .build()

            val response = externalClient.newCall(request).execute()
            if (!response.isSuccessful) return@withContext emptyList()

            val body = response.body?.string() ?: return@withContext emptyList()
            parsePanSouResponse(body)
        }
    }

    private fun parsePanSouResponse(jsonStr: String): List<SearchResult> {
        return try {
            val root = json.parseToJsonElement(jsonStr).jsonObject
            val code = root["code"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: -1
            if (code != 0) return emptyList()

            val data = root["data"]?.jsonObject ?: return emptyList()
            val merged = data["merged_by_type"]?.jsonObject ?: return emptyList()
            val quarkList = merged["quark"]?.jsonArray ?: return emptyList()

            quarkList.mapNotNull { element ->
                val item = element.jsonObject
                val url = item["url"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val note = item["note"]?.jsonPrimitive?.contentOrNull ?: ""
                val datetime = item["datetime"]?.jsonPrimitive?.contentOrNull
                val source = item["source"]?.jsonPrimitive?.contentOrNull
                val channel = item["channel"]?.jsonPrimitive?.contentOrNull

                // 解析标题：note 格式为 "标题【简介】描述" 或直接是标题
                val titlePattern = Regex("^(.*?)(?:【(?:简介|介绍|描述)】?[:：]?(.*))?$")
                val match = titlePattern.matchEntire(note)
                val title = match?.groupValues?.get(1)?.trim() ?: note
                val description = match?.groupValues?.get(2)?.trim()

                SearchResult(
                    shareUrl = url,
                    title = title,
                    description = description,
                    datetime = datetime,
                    source = source ?: "PanSou",
                    channel = channel
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
