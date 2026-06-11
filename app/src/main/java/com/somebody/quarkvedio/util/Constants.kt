package com.somebody.quarkvedio.util

/**
 * 应用常量定义
 */
object Constants {
    
    // 默认服务器配置
    const val DEFAULT_SERVER_HOST = "https://lengfeng1360-quarkplayer.hf.space"
    const val DEFAULT_SERVER_PORT = 443
    const val DEFAULT_BASE_URL = "https://lengfeng1360-quarkplayer.hf.space"
    
    // 网络超时配置
    const val CONNECT_TIMEOUT_SECONDS = 30L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 30L
    
    // SSE 超时配置
    const val SSE_TIMEOUT_SECONDS = 300L // 5分钟
    
    // DataStore 文件名
    const val PREFERENCES_FILE_NAME = "quark_vedio_prefs"
    const val COOKIE_STORE_FILE_NAME = "cookie_store.json"
    
    // API 路径常量
    object ApiPath {
        // 认证相关
        const val LOGIN = "/login"
        const val REGISTER = "/register"
        const val LOGOUT = "/logout"
        const val PUBLIC_CONFIG = "/api/public_config"
        
        // 任务管理
        const val ADD_TASK = "/api/add_task"
        const val RUN_SCRIPT_NOW = "/run_script_now"
        const val TASK_SUGGESTIONS = "/task_suggestions"
        
        // 网盘操作
        const val GET_SHARE_DETAIL = "/get_share_detail"
        const val GET_SAVEPATH_DETAIL = "/get_savepath_detail"
        const val TRANSFER = "/api/transfer"
        const val TRANSFER_WITH_STRUCTURE = "/api/transfer_with_structure"
        const val DELETE_FILE = "/delete_file"
        
        // Alist 媒体库
        const val STORAGE_INFO = "/api/library/storage_info"
        const val FS_LIST = "/api/library/fs/list"
        const val FS_GET = "/api/library/fs/get"
        const val FS_DOWNLOAD = "/api/library/fs/download"
        const val FS_DELETE = "/api/library/fs/delete"
        
        // AI 辅助
        const val AI_SORT = "/api/library/comprehensive-ai-sort"
        
        // 配置管理
        const val ADMIN_CONFIG = "/api/admin/config"
        const val UPDATE = "/update"
    }
    
    // Intent 参数常量
    object IntentExtra {
        const val SHARE_URL = "share_url"
        const val DOWNLOAD_URL = "download_url"
        const val VIDEO_TITLE = "video_title"
        const val FILE_PATH = "file_path"
    }
}