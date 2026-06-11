package com.somebody.quarkvedio.ui.navigation

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.somebody.quarkvedio.ui.screen.auth.LoginScreen
import com.somebody.quarkvedio.ui.screen.auth.LoginViewModel
import com.somebody.quarkvedio.ui.screen.auth.RegisterScreen
import com.somebody.quarkvedio.ui.screen.auth.RegisterViewModel
import com.somebody.quarkvedio.ui.screen.library.LibraryScreen
import com.somebody.quarkvedio.ui.screen.library.LibraryViewModel
import com.somebody.quarkvedio.ui.screen.search.SearchScreen
import com.somebody.quarkvedio.ui.screen.search.SearchViewModel
import com.somebody.quarkvedio.ui.screen.settings.SettingsScreen
import com.somebody.quarkvedio.ui.screen.settings.SettingsViewModel
import com.somebody.quarkvedio.ui.screen.share.ShareDetailScreen
import com.somebody.quarkvedio.ui.screen.share.ShareDetailViewModel
import com.somebody.quarkvedio.ui.screen.player.PlayerScreen
import com.somebody.quarkvedio.ui.screen.player.PlayerViewModel
import com.somebody.quarkvedio.ui.screen.task.AddTaskScreen
import com.somebody.quarkvedio.ui.screen.task.AddTaskViewModel
import com.somebody.quarkvedio.ui.screen.task.TaskLogScreen
import com.somebody.quarkvedio.ui.screen.task.TaskLogViewModel
import com.somebody.quarkvedio.ui.screen.transfer.TransferScreen
import com.somebody.quarkvedio.ui.screen.transfer.TransferViewModel
import com.somebody.quarkvedio.ui.screen.welcome.WelcomeScreen
import com.somebody.quarkvedio.ui.screen.welcome.WelcomeViewModel

private const val TAG = "NavGraph"

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun QuarkVedioNavGraph(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val welcomeViewModel: WelcomeViewModel = hiltViewModel()
    val destination by welcomeViewModel.destination.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val activity = LocalContext.current as? android.app.Activity

    val showWelcome = destination == null
    val showTabContent = currentRoute == null || currentRoute == "search"

    Log.d(TAG, "render: destination=$destination, currentRoute=$currentRoute, showTabContent=$showTabContent")

    BackHandler(enabled = showTabContent && !showWelcome) {
        activity?.finish()
    }

    // 初始路由：未登录时导航到 login
    LaunchedEffect(destination) {
        if (destination == "login") {
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    // 记录已访问过的 Tab，首次访问后 composable 永不离开 composition
    val visitedTabs = remember { mutableStateOf(setOf(0)) }

    LaunchedEffect(selectedTab) {
        visitedTabs.value += selectedTab
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showTabContent && !showWelcome) {
                BottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { index ->
                        selectedTab = index
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // NavHost：仅管理详情页路由，startDestination 为占位
            NavHost(
                navController = navController,
                startDestination = "search"
            ) {
                composable("search") {}
                composable("login") {
                    val vm: LoginViewModel = hiltViewModel()
                    LoginScreen(navController = navController, viewModel = vm)
                }
                composable("register") {
                    val vm: RegisterViewModel = hiltViewModel()
                    RegisterScreen(navController = navController, viewModel = vm)
                }
                composable(
                    route = "share_detail/{shareUrl}",
                    arguments = listOf(navArgument("shareUrl") { type = NavType.StringType })
                ) { backStackEntry ->
                    val shareUrl = backStackEntry.arguments?.getString("shareUrl") ?: ""
                    val vm: ShareDetailViewModel = hiltViewModel()
                    ShareDetailScreen(shareUrl = shareUrl, navController = navController, viewModel = vm)
                }
                composable(
                    route = "player/{filePath}/{title}",
                    arguments = listOf(
                        navArgument("filePath") { type = NavType.StringType },
                        navArgument("title") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val filePath = backStackEntry.arguments?.getString("filePath") ?: ""
                    val title = backStackEntry.arguments?.getString("title") ?: ""
                    val vm: PlayerViewModel = hiltViewModel()
                    PlayerScreen(filePath = filePath, title = title, navController = navController, viewModel = vm)
                }
                composable(
                    route = "add_task?shareUrl={shareUrl}",
                    arguments = listOf(
                        navArgument("shareUrl") { type = NavType.StringType; defaultValue = "" }
                    )
                ) { backStackEntry ->
                    val shareUrl = backStackEntry.arguments?.getString("shareUrl") ?: ""
                    val vm: AddTaskViewModel = hiltViewModel()
                    AddTaskScreen(shareUrl = shareUrl, navController = navController, viewModel = vm)
                }
                composable(
                    route = "task_log/{taskName}",
                    arguments = listOf(navArgument("taskName") { type = NavType.StringType })
                ) { backStackEntry ->
                    val taskName = backStackEntry.arguments?.getString("taskName") ?: ""
                    val vm: TaskLogViewModel = hiltViewModel()
                    TaskLogScreen(taskName = taskName, navController = navController, viewModel = vm)
                }
                composable(
                    route = "transfer/{shareUrl}",
                    arguments = listOf(navArgument("shareUrl") { type = NavType.StringType })
                ) { backStackEntry ->
                    val shareUrl = backStackEntry.arguments?.getString("shareUrl") ?: ""
                    val vm: TransferViewModel = hiltViewModel()
                    TransferScreen(shareUrl = shareUrl, navController = navController, viewModel = vm)
                }
            }

            // Tab 内容：已访问的 Tab 始终保留在 composition 中
            // 非选中项用 alpha(0f) + pointerInteropFilter 隐藏且拦截所有触摸
            // pointerInteropFilter 在 Android 框架层拦截 MotionEvent，子元素完全无法接收
            // 选中项最后渲染，在 z 轴最上方，正常接收触摸事件
            if (!showWelcome && showTabContent) {
                val hiddenModifier = Modifier.fillMaxSize().alpha(0f).pointerInteropFilter { true }
                if (0 in visitedTabs.value && selectedTab != 0) {
                    Box(modifier = hiddenModifier) {
                        val vm: SearchViewModel = hiltViewModel()
                        SearchScreen(navController = navController, viewModel = vm)
                    }
                }
                if (1 in visitedTabs.value && selectedTab != 1) {
                    Box(modifier = hiddenModifier) {
                        val vm: TransferViewModel = hiltViewModel()
                        TransferScreen(shareUrl = "", navController = navController, viewModel = vm)
                    }
                }
                if (2 in visitedTabs.value && selectedTab != 2) {
                    Box(modifier = hiddenModifier) {
                        val vm: LibraryViewModel = hiltViewModel()
                        LibraryScreen(navController = navController, viewModel = vm)
                    }
                }
                if (3 in visitedTabs.value && selectedTab != 3) {
                    Box(modifier = hiddenModifier) {
                        val vm: SettingsViewModel = hiltViewModel()
                        SettingsScreen(navController = navController, viewModel = vm)
                    }
                }
                // 选中的 Tab 最后渲染，在 z 轴最上方
                when (selectedTab) {
                    0 -> { val vm: SearchViewModel = hiltViewModel(); SearchScreen(navController = navController, viewModel = vm) }
                    1 -> { val vm: TransferViewModel = hiltViewModel(); TransferScreen(shareUrl = "", navController = navController, viewModel = vm) }
                    2 -> { val vm: LibraryViewModel = hiltViewModel(); LibraryScreen(navController = navController, viewModel = vm) }
                    3 -> { val vm: SettingsViewModel = hiltViewModel(); SettingsScreen(navController = navController, viewModel = vm) }
                }
            }

            // WelcomeScreen 覆盖层
            if (showWelcome) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    WelcomeScreen()
                }
            }
        }
    }
}
