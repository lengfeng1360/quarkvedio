package com.somebody.quarkvedio.ui.navigation

/**
 * 导航路由定义
 * sealed class 定义所有页面路由常量
 */
sealed class Screen(val route: String) {

    // ===== 启动流程 =====
    /** 欢迎页 - 启动时展示，完成认证检查后跳转 */
    object Welcome : Screen("welcome")

    // ===== 认证流程 =====
    /** 登录页面 */
    object Login : Screen("login")

    /** 注册页面 */
    object Register : Screen("register")

    // ===== 主流程 - 底部导航 =====
    /** 搜索页面 */
    object Search : Screen("search")

    /** 媒体库浏览 */
    object Library : Screen("library")

    /** 设置页面 */
    object Settings : Screen("settings")

    // ===== 详情流程 =====
    /** 分享详情 - 包含 shareUrl 参数 */
    object ShareDetail : Screen("share_detail/{shareUrl}") {
        fun createRoute(shareUrl: String): String {
            return "share_detail/${encodeUrl(shareUrl)}"
        }
    }

    /** 视频播放 - 包含 filePath 和 title 参数 */
    object Player : Screen("player/{filePath}/{title}") {
        fun createRoute(filePath: String, title: String): String {
            return "player/${encodeUrl(filePath)}/${encodeUrl(title)}"
        }
    }

    /** 添加任务 - 包含可选的 shareUrl 参数 */
    object AddTask : Screen("add_task?shareUrl={shareUrl}") {
        fun createRoute(shareUrl: String? = null): String {
            return if (shareUrl != null) {
                "add_task?shareUrl=${encodeUrl(shareUrl)}"
            } else {
                "add_task"
            }
        }
    }

    /** 任务日志 - 包含 taskName 参数 */
    object TaskLog : Screen("task_log/{taskName}") {
        fun createRoute(taskName: String): String {
            return "task_log/${encodeUrl(taskName)}"
        }
    }

    /** 转存页面 - 底部导航入口（无参数） */
    object Transfer : Screen("transfer") {
        fun createRoute(shareUrl: String): String {
            return "transfer/${encodeUrl(shareUrl)}"
        }
        fun tabRoute(): String = "transfer"
    }
}

/**
 * 底部导航栏的 Tab 定义
 */
enum class BottomNavTab(
    val route: String,
    val label: String,
    val icon: String
) {
    Search(Screen.Search.route, "搜索", "search"),
    Transfer(Screen.Transfer.tabRoute(), "转存", "cloud_upload"),
    Library(Screen.Library.route, "媒体库", "video_library"),
    Settings(Screen.Settings.route, "设置", "settings")
}

/**
 * URL 编码辅助函数
 * 对路由参数中的特殊字符进行编码
 */
private fun encodeUrl(url: String): String {
    return java.net.URLEncoder.encode(url, "UTF-8")
}

/**
 * URL 解码辅助函数
 */
fun decodeUrl(encoded: String): String {
    return java.net.URLDecoder.decode(encoded, "UTF-8")
}