package com.somebody.quarkvedio.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.somebody.quarkvedio.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DataStore 扩展属性
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = Constants.PREFERENCES_FILE_NAME)

/**
 * 用户偏好数据存储
 * 管理用户配置信息
 */
@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // 偏好设置 Key 定义
    private object PreferencesKeys {
        val SERVER_HOST = stringPreferencesKey("server_host")
        val SERVER_PORT = stringPreferencesKey("server_port")
        val BASE_URL = stringPreferencesKey("base_url")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USERNAME = stringPreferencesKey("username")
        val IS_ADMIN = booleanPreferencesKey("is_admin")
        val PLAYBACK_POSITIONS = stringPreferencesKey("playback_positions")
    }
    
    /**
     * 获取服务器主机地址
     */
    val serverHost: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.SERVER_HOST] ?: Constants.DEFAULT_SERVER_HOST
    }
    
    /**
     * 获取服务器端口
     */
    val serverPort: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.SERVER_PORT]?.toIntOrNull() ?: Constants.DEFAULT_SERVER_PORT
    }
    
    /**
     * 获取完整 BaseUrl
     */
    val baseUrl: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.BASE_URL] ?: Constants.DEFAULT_BASE_URL
    }
    
    /**
     * 获取登录状态
     * 返回 null 表示 DataStore 尚未加载完成
     */
    val isLoggedIn: Flow<Boolean?> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.IS_LOGGED_IN]
    }
    
    /**
     * 获取用户名
     */
    val username: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.USERNAME] ?: ""
    }
    
    /**
     * 获取是否为管理员
     */
    val isAdmin: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.IS_ADMIN] ?: false
    }
    
    /**
     * 保存服务器配置
     */
    suspend fun saveServerConfig(host: String, port: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SERVER_HOST] = host
            preferences[PreferencesKeys.SERVER_PORT] = port.toString()
            preferences[PreferencesKeys.BASE_URL] = "http://$host:$port"
        }
    }
    
    /**
     * 保存完整 BaseUrl
     */
    suspend fun saveBaseUrl(baseUrl: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.BASE_URL] = baseUrl
        }
    }
    
    /**
     * 保存登录状态
     */
    suspend fun saveLoginState(isLoggedIn: Boolean, username: String = "", isAdmin: Boolean = false) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] = isLoggedIn
            preferences[PreferencesKeys.USERNAME] = username
            preferences[PreferencesKeys.IS_ADMIN] = isAdmin
        }
    }
    
    private val positionsMapSerializer = MapSerializer(String.serializer(), Long.serializer())

    /**
     * 保存播放进度
     */
    suspend fun savePlaybackPosition(filePath: String, positionMs: Long) {
        context.dataStore.edit { preferences ->
            val json = preferences[PreferencesKeys.PLAYBACK_POSITIONS] ?: "{}"
            val positions = try {
                Json.decodeFromString(positionsMapSerializer, json).toMutableMap()
            } catch (_: Exception) {
                mutableMapOf()
            }
            if (positionMs > 0) {
                positions[filePath] = positionMs
            } else {
                positions.remove(filePath)
            }
            preferences[PreferencesKeys.PLAYBACK_POSITIONS] = Json.encodeToString(positionsMapSerializer, positions)
        }
    }

    /**
     * 获取播放进度
     */
    suspend fun getPlaybackPosition(filePath: String): Long {
        val preferences = context.dataStore.data.first()
        val json = preferences[PreferencesKeys.PLAYBACK_POSITIONS] ?: "{}"
        return try {
            val positions = Json.decodeFromString(positionsMapSerializer, json)
            positions[filePath] ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * 清除所有偏好设置（退出登录）
     * 先 clear 再显式设置 isLoggedIn = false，
     * 确保 Flow 发出 false（而非 null），触发认证守卫跳转
     */
    suspend fun clear() {
        context.dataStore.edit { it.clear() }
        context.dataStore.edit { it[PreferencesKeys.IS_LOGGED_IN] = false }
    }
}