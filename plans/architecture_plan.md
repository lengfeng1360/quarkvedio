# QuarkVedio App 架构设计计划

## 1. 项目概述

QuarkVedio 是一个基于夸克网盘的视频播放与管理应用，核心功能流程为：
**搜索视频资源 → 浏览/查看分享详情 → 转存到网盘 → 通过 Alist 媒体库浏览 → 播放视频**

后端提供基于 Cookie/Session 的认证机制，以及任务管理、网盘操作、Alist 媒体库、AI 辅助等 API。

---

## 2. 技术栈选型

| 类别 | 技术 | 说明 |
|:---|:---|:---|
| 开发语言 | Kotlin | 主开发语言 |
| UI框架 | Jetpack Compose + Material3 | 声明式UI |
| 架构模式 | MVVM + Clean Architecture | 三层分离 |
| 依赖注入 | Hilt | Google官方DI，与Compose深度集成 |
| 网络框架 | OkHttp + Retrofit | 按要求使用 |
| 序列化 | Kotlinx Serialization | Kotlin原生序列化，替代Gson |
| 本地存储 | DataStore Preferences | 轻量KV存储，替代SharedPreferences |
| 导航 | Navigation Compose | 单Activity多Screen导航 |
| 视频播放 | Media3 ExoPlayer | Google最新播放器框架 |
| 图片加载 | Coil | Kotlin优先的图片加载库 |
| Cookie管理 | OkHttp CookieJar | 持久化Cookie实现Session认证 |
| SSE流式处理 | OkHttp 原生请求 | 自定义SSE解析器处理流式日志 |
| 协程/异步 | Kotlin Coroutines + Flow | 异步数据流 |

---

## 3. 整体架构图

```mermaid
graph TB
    subgraph UI Layer
        S[Screen - Composable]
        VM[ViewModel - StateFlow]
    end

    subgraph Domain Layer
        UC[UseCase]
        RI[Repository Interface]
        DM[Domain Model]
    end

    subgraph Data Layer
        RImpl[Repository Implementation]
        API[Retrofit API Service]
        DS[DataStore - Local]
        CJ[CookieJar - Session]
    end

    subgraph External
        BE[Backend Server]
        AL[Alist Server]
    end

    S --> VM
    VM --> UC
    UC --> RI
    RI --> RImpl
    RImpl --> API
    RImpl --> DS
    RImpl --> CJ
    API --> BE
    API --> AL

    VM -->|StateFlow| S
    RImpl -->|Domain Model| UC
```

---

## 4. 包结构设计

```
com.somebody.quarkvedio/
│
├── QuarkVedioApp.kt              # Application类 - Hilt入口
├── MainActivity.kt               # 单Activity - Compose宿主
│
├── di/                           # 依赖注入模块
│   ├── NetworkModule.kt          # OkHttp/Retrofit/CookieJar提供
│   ├── RepositoryModule.kt       # Repository绑定
│   ├── UseCaseModule.kt          # UseCase提供
│   └── DataStoreModule.kt        # DataStore提供
│
├── data/                         # 数据层
│   ├── api/                      # Retrofit API接口定义
│   │   ├── AuthApiService.kt     # 登录/注册/退出
│   │   ├── TaskApiService.kt     # 任务管理 + SSE
│   │   ├── QuarkPanApiService.kt # 夸克网盘操作
│   │   ├── AlistApiService.kt    # Alist媒体库
│   │   └── AiApiService.kt       # AI辅助接口
│   │
│   ├── model/                    # 数据模型 - DTO
│   │   ├── request/              # 请求体模型
│   │   │   ├── LoginRequest.kt
│   │   │   ├── RegisterRequest.kt
│   │   │   ├── AddTaskRequest.kt
│   │   │   ├── TransferRequest.kt
│   │   │   ├── RunTaskRequest.kt
│   │   │   ├── FsListRequest.kt
│   │   │   ├── FsGetRequest.kt
│   │   │   ├── AiSortRequest.kt
│   │   │   └── DeleteRequest.kt
│   │   ├── response/             # 响应体模型
│   │   │   ├── ApiResponse.kt    # 通用响应包装 - success/message/data
│   │   │   ├── PublicConfigResponse.kt
│   │   │   ├── TaskSuggestionResponse.kt
│   │   │   ├── ShareDetailResponse.kt
│   │   │   ├── SavePathDetailResponse.kt
│   │   │   ├── FsListResponse.kt
│   │   │   ├── FsGetResponse.kt
│   │   │   ├── DownloadUrlResponse.kt
│   │   │   └── AiSortResponse.kt
│   │   └── dto/                  # 具体数据传输对象
│   │       ├── TaskDto.kt
│   │       ├── FileItemDto.kt
│   │       ├── PathInfoDto.kt
│   │       ├── StorageInfoDto.kt
│   │       └── SuggestionDto.kt
│   │
│   ├── repository/               # Repository实现
│   │   ├── AuthRepositoryImpl.kt
│   │   ├── TaskRepositoryImpl.kt
│   │   ├── QuarkPanRepositoryImpl.kt
│   │   ├── AlistRepositoryImpl.kt
│   │   └── AiRepositoryImpl.kt
│   │
│   ├── local/                    # 本地数据源
│   │   ├── CookieStore.kt        # Cookie持久化存储
│   │   ├── UserPreferences.kt    # DataStore用户偏好
│   │   └── SseParser.kt          # SSE事件流解析器
│   │
│   └── network/                  # 网络相关配置
│   │   ├── CookieJarImpl.kt      # OkHttp CookieJar实现
│   │   ├── SessionInterceptor.kt # 请求拦截器 - 添加Cookie
│   │   ├── BaseUrlInterceptor.kt # 动态BaseUrl拦截器
│   │   └── SseCall.kt            # SSE请求封装
│
├── domain/                       # 领域层
│   ├── model/                    # 领域模型 - 业务对象
│   │   ├── User.kt
│   │   ├── Task.kt
│   │   ├── VideoFile.kt
│   │   ├── ShareInfo.kt
│   │   ├── SearchResult.kt
│   │   ├── SavePath.kt
│   │   └── PublicConfig.kt
│   │
│   ├── repository/               # Repository接口
│   │   ├── AuthRepository.kt
│   │   ├── TaskRepository.kt
│   │   ├── QuarkPanRepository.kt
│   │   ├── AlistRepository.kt
│   │   └── AiRepository.kt
│   │
│   └── usecase/                  # 用例 - 单一业务逻辑
│   ├── auth/
│   │   ├── LoginUseCase.kt
│   │   ├── RegisterUseCase.kt
│   │   ├── LogoutUseCase.kt
│   │   └── GetPublicConfigUseCase.kt
│   ├── task/
│   │   ├── AddTaskUseCase.kt
│   │   ├── RunTaskUseCase.kt       # 返回SSE Flow
│   │   ├── SearchResourceUseCase.kt
│   ├── pan/
│   │   ├── GetShareDetailUseCase.kt
│   │   ├── BrowseSavePathUseCase.kt
│   │   ├── TransferFileUseCase.kt
│   │   ├── TransferWithStructureUseCase.kt
│   │   ├── DeleteFileUseCase.kt
│   ├── library/
│   │   ├── GetFsListUseCase.kt
│   │   ├── GetFsDetailUseCase.kt
│   │   ├── GetDownloadUrlUseCase.kt
│   │   ├── BatchDeleteUseCase.kt
│   ├── ai/
│   │   ├── AiSortUseCase.kt
│
├── ui/                           # UI层
│   ├── navigation/               # 导航体系
│   │   ├── NavGraph.kt           # 导航图定义
│   │   ├── Screen.kt             # 路径常量定义
│   │   ├── BottomNavBar.kt       # 底部导航栏
│   │
│   ├── theme/                    # 主题 - 已存在
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   ├── Type.kt
│   │
│   ├── component/                # 共享UI组件
│   │   ├── LoadingIndicator.kt
│   │   ├── ErrorView.kt
│   │   ├── VideoCard.kt
│   │   ├── FileItemRow.kt
│   │   ├── EmptyView.kt
│   │   ├── TopAppBar.kt
│   │   ├── SearchBar.kt
│   │   ├── SwipeRefresh.kt
│   │
│   ├── screen/                   # 各功能页面
│   │   ├── auth/
│   │   │   ├── LoginScreen.kt
│   │   │   ├── LoginViewModel.kt
│   │   │   ├── RegisterScreen.kt
│   │   │   ├── RegisterViewModel.kt
│   │   │
│   │   ├── home/
│   │   │   ├── HomeScreen.kt
│   │   │   ├── HomeViewModel.kt
│   │   │
│   │   ├── search/
│   │   │   ├── SearchScreen.kt
│   │   │   ├── SearchViewModel.kt
│   │   │
│   │   ├── share/
│   │   │   ├── ShareDetailScreen.kt  # 分享详情 - 文件列表
│   │   │   ├── ShareDetailViewModel.kt
│   │   │
│   │   ├── library/
│   │   │   ├── LibraryScreen.kt      # 媒体库浏览
│   │   │   ├── LibraryViewModel.kt
│   │   │
│   │   ├── player/
│   │   │   ├── PlayerScreen.kt       # 视频播放
│   │   │   ├── PlayerViewModel.kt
│   │   │
│   │   ├── task/
│   │   │   ├── TaskListScreen.kt     # 任务列表
│   │   │   ├── TaskListViewModel.kt
│   │   │   ├── AddTaskScreen.kt      # 添加任务
│   │   │   ├── AddTaskViewModel.kt
│   │   │   ├── TaskLogScreen.kt      # SSE日志查看
│   │   │   ├── TaskLogViewModel.kt
│   │   │
│   │   ├── settings/
│   │   │   ├── SettingsScreen.kt
│   │   │   ├── SettingsViewModel.kt
│   │   │
│   ├── state/                   # UI状态模型
│   │   ├── UiState.kt           # 通用UI状态封装
│   │   ├── LoginUiState.kt
│   │   ├── HomeUiState.kt
│   │   ├── SearchUiState.kt
│   │   ├── LibraryUiState.kt
│   │   ├── PlayerUiState.kt
│   │   ├── TaskUiState.kt
│   │   ├── SettingsUiState.kt
│
├── util/                        # 工具类
│   ├── NetworkResult.kt         # 网络结果封装 - Success/Error/Loading
│   ├── Constants.kt             # 常量定义
│   ├── Extensions.kt            # Kotlin扩展函数
│   └── UrlParser.kt             # 分享链接解析工具
```

---

## 5. 导航体系设计

```mermaid
graph LR
    subgraph Auth Flow
        Login[LoginScreen]
        Register[RegisterScreen]
    end

    subgraph Main Flow - BottomNav
        Home[HomeScreen]
        Search[SearchScreen]
        Library[LibraryScreen]
        Tasks[TaskListScreen]
        Settings[SettingsScreen]
    end

    subgraph Detail Flow
        ShareDetail[ShareDetailScreen]
        Player[PlayerScreen]
        AddTask[AddTaskScreen]
        TaskLog[TaskLogScreen]
    end

    Login -->|登录成功| Home
    Login -->|跳转注册| Register
    Register -->|注册成功| Login

    Home -->|浏览媒体库| Library
    Home -->|搜索| Search

    Search -->|点击搜索结果| ShareDetail
    ShareDetail -->|转存后播放| Player
    ShareDetail -->|创建任务| AddTask

    Library -->|点击视频文件| Player
    Library -->|查看目录| Library

    Tasks -->|添加任务| AddTask
    Tasks -->|运行任务| TaskLog
```

### 导航路由定义

```kotlin
sealed class Screen(val route: String) {
    // Auth
    object Login : Screen("login")
    object Register : Screen("register")
    
    // Main - BottomNav
    object Home : Screen("home")
    object Search : Screen("search")
    object Library : Screen("library")
    object Tasks : Screen("tasks")
    object Settings : Screen("settings")
    
    // Detail
    object ShareDetail : Screen("share_detail/{shareUrl}")
    object Player : Screen("player/{downloadUrl}/{title}")
    object AddTask : Screen("add_task")
    object TaskLog : Screen("task_log")
}
```

---

## 6. 核心数据流设计

### 6.1 认证流程 - Cookie Session 管理

```mermaid
sequenceDiagram
    participant User
    participant LoginVM
    participant AuthRepo
    participant AuthApi
    participant CookieJar
    participant OkHttp

    User->>LoginVM: 输入用户名密码
    LoginVM->>AuthRepo: login - username/password
    AuthRepo->>AuthApi: POST /login
    AuthApi->>OkHttp: 发送表单请求
    OkHttp->>CookieJar: 保存响应中的Set-Cookie
    CookieJar-->>OkHttp: Cookie已持久化
    OkHttp-->>AuthApi: 302重定向 - 登录成功
    AuthApi-->>AuthRepo: 登录结果
    AuthRepo-->>LoginVM: 更新登录状态
    LoginVM-->>User: 导航到HomeScreen

    Note over CookieJar: 后续所有请求自动携带Cookie
    Note over OkHttp: SessionInterceptor自动添加Cookie头
```

**关键实现**：`CookieJarImpl` 需要将 Cookie 持久化到 DataStore/文件，确保 Session 在应用重启后仍然有效。

### 6.2 视频播放流程

```mermaid
sequenceDiagram
    participant User
    participant PlayerVM
    participant AlistRepo
    participant AlistApi
    participant ExoPlayer

    User->>PlayerVM: 点击视频文件
    PlayerVM->>AlistRepo: getDownloadUrl - path
    AlistRepo->>AlistApi: GET /api/library/fs/download
    AlistApi-->>AlistRepo: download_url
    AlistRepo-->>PlayerVM: 下载链接
    PlayerVM->>ExoPlayer: 设置MediaSource
    ExoPlayer-->>User: 播放视频
```

### 6.3 SSE 任务日志流程

```mermaid
sequenceDiagram
    participant User
    participant TaskLogVM
    participant TaskRepo
    participant OkHttp
    participant SseParser
    participant Server

    User->>TaskLogVM: 点击运行任务
    TaskLogVM->>TaskRepo: runTask - tasklist
    TaskRepo->>OkHttp: POST /run_script_now - SSE请求
    OkHttp->>Server: 发起长连接请求
    Server-->>OkHttp: text/event-stream 响应
    OkHttp-->>SseParser: 解析data行
    SseParser-->>TaskRepo: Flow of log lines
    TaskRepo-->>TaskLogVM: SharedFlow日志流
    TaskLogVM-->>User: 实时显示日志
```

---

## 7. 网络层详细设计

### 7.1 Retrofit API Service 定义

根据后端API文档，定义以下接口：

```kotlin
// AuthApiService.kt
interface AuthApiService {
    @FormUrlEncoded
    @POST("/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<Unit>  // 302重定向，通过Cookie判断成功

    @FormUrlEncoded
    @POST("/register")
    suspend fun register(
        @Field("username") username: String,
        @Field("password") password: String,
        @Field("confirm_password") confirmPassword: String,
        @Field("invite_code") inviteCode: String
    ): Response<Unit>

    @GET("/logout")
    suspend fun logout(): Response<Unit>

    @GET("/api/public_config")
    suspend fun getPublicConfig(): ApiResponse<PublicConfigData>
}

// TaskApiService.kt
interface TaskApiService {
    @POST("/api/add_task")
    suspend fun addTask(@Body request: AddTaskRequest): ApiResponse<TaskDto>

    @GET("/task_suggestions")
    suspend fun searchResource(
        @Query("q") query: String,
        @Query("d") deepSearch: String?
    ): ApiResponse<List<SuggestionDto>>
}

// 注意：SSE请求不走Retrofit，直接用OkHttp原始请求

// QuarkPanApiService.kt
interface QuarkPanApiService {
    @POST("/get_share_detail")
    suspend fun getShareDetail(@Body request: ShareDetailRequest): ApiResponse<ShareDetailData>

    @GET("/get_savepath_detail")
    suspend fun browseSavePath(
        @Query("path") path: String?,
        @Query("fid") fid: String?
    ): ApiResponse<SavePathData>

    @POST("/api/transfer")
    suspend fun transfer(@Body request: TransferRequest): ApiResponse<Unit>

    @POST("/api/transfer_with_structure")
    suspend fun transferWithStructure(@Body request: TransferStructureRequest): ApiResponse<Unit>

    @POST("/delete_file")
    suspend fun deleteFile(@Body request: DeleteFileRequest): ApiResponse<Unit>
}

// AlistApiService.kt
interface AlistApiService {
    @GET("/api/library/storage_info")
    suspend fun getStorageInfo(): ApiResponse<StorageInfoData>

    @POST("/api/library/fs/list")
    suspend fun getFsList(@Body request: FsListRequest): ApiResponse<FsListData>

    @POST("/api/library/fs/get")
    suspend fun getFsDetail(@Body request: FsGetRequest): ApiResponse<FsDetailData>

    @GET("/api/library/fs/download")
    suspend fun getDownloadUrl(@Query("path") path: String): ApiResponse<DownloadUrlData>

    @POST("/api/library/fs/delete")
    suspend fun batchDelete(@Body request: BatchDeleteRequest): ApiResponse<Unit>
}

// AiApiService.kt
interface AiApiService {
    @POST("/api/library/comprehensive-ai-sort")
    suspend fun aiSort(@Body request: AiSortRequest): ApiResponse<AiSortData>
}
```

### 7.2 Cookie 管理

```kotlin
// CookieJarImpl.kt - 持久化Cookie实现
class CookieJarImpl(private val cookieStore: CookieStore) : CookieJar {
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookieStore.saveCookies(url, cookies)
    }
    
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore.loadCookies(url)
    }
}

// CookieStore.kt - 基于DataStore的Cookie持久化
class CookieStore(private val dataStore: DataStore<Preferences>) {
    // 序列化Cookie列表为JSON字符串存储
    // 加载时反序列化并过滤过期Cookie
}
```

### 7.3 SSE 处理

```kotlin
// SseCall.kt - SSE请求封装
class SseCall(private val okHttpClient: OkHttpClient) {
    fun execute(request: Request): Flow<SseEvent> = callbackFlow {
        val call = okHttpClient.newCall(request)
        val response = call.execute()
        val source = response.body?.source()
        
        try {
            while (!source.exhausted()) {
                val line = source.readUtf8Line()
                if (line.startsWith("data: ")) {
                    val data = line.removePrefix("data: ")
                    trySend(SseEvent(data = data))
                }
            }
        } finally {
            call.cancel()
            close()
        }
    }
}
```

---

## 8. ViewModel 状态管理设计

采用 `StateFlow` + sealed class 模式管理UI状态：

```kotlin
// UiState.kt - 通用状态封装
sealed class UiState<T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error<T>(val message: String) : UiState<T>()
}

// 各ViewModel示例
class LibraryViewModel(
    private val getFsListUseCase: GetFsListUseCase,
    private val getDownloadUrlUseCase: GetDownloadUrlUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<FsListData>>(UiState.Loading)
    val uiState: StateFlow<UiState<FsListData>> = _uiState.asStateFlow()

    fun loadFiles(path: String) {
        viewModelScope.launch {
            getFsListUseCase(path)
                .onStart { _uiState.value = UiState.Loading }
                .catch { _uiState.value = UiState.Error(it.message ?: "未知错误") }
                .collect { _uiState.value = UiState.Success(it) }
        }
    }
}
```

---

## 9. 依赖配置计划

需要在 `gradle/libs.versions.toml` 中添加的依赖：

```toml
[versions]
# 已有版本保持不变
hilt = "2.48"
hiltNavigationCompose = "1.1.0"
navigationCompose = "2.7.5"
retrofit = "2.9.0"
okhttp = "4.12.0"
kotlinxSerialization = "1.6.0"
retrofitKotlinxSerialization = "1.0.0"
dataStore = "1.0.0"
media3 = "1.2.0"
coil = "2.5.0"
coroutines = "1.7.3"

[libraries]
# 新增
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerialization" }
retrofit-kotlinx-serialization = { group = "com.jakewharton.retrofit", name = "retrofit2-kotlinx-serialization-converter", version.ref = "retrofitKotlinxSerialization" }
datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "dataStore" }
media3-exoplayer = { group = "androidx.media3", name = "media3-exoplayer", version.ref = "media3" }
media3-ui = { group = "androidx.media3", name = "media3-ui", version.ref = "media3" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }

[plugins]
# 新增
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

**build.gradle.kts 变更**：
- 根 `build.gradle.kts`：添加 Hilt 和 Serialization 插件
- `app/build.gradle.kts`：添加所有新依赖，添加 Hilt/Serialization 插件

---

## 10. 关键功能模块设计

### 10.1 视频播放模块

```mermaid
graph TB
    subgraph Player模块
        PS[PlayerScreen - Compose]
        PV[PlayerViewModel]
        EP[ExoPlayer实例]
        DL[DownloadUrl获取]
        
        PS --> PV
        PV --> EP
        PV --> DL
        DL -->|下载链接| EP
        EP -->|PlayerState| PV
        PV -->|UiState| PS
    end
```

- `PlayerViewModel` 持有 ExoPlayer 实例（通过 Hilt 注入或自行创建）
- 播放前先通过 `GetDownloadUrlUseCase` 获取直链
- 支持播放控制：进度条、全屏切换、倍速播放
- Compose 使用 `AndroidView` 包裹 ExoPlayer 的 `PlayerView`

### 10.2 搜索与资源发现模块

```mermaid
graph TB
    subgraph 搜索流程
        SS[SearchScreen]
        SVM[SearchViewModel]
        SR[SearchResourceUseCase]
        SA[TaskApi - /task_suggestions]
        
        SS --> SVM
        SVM --> SR
        SR --> SA
    end

    subgraph 分享详情流程
        SDS[ShareDetailScreen]
        SDVM[ShareDetailViewModel]
        GSD[GetShareDetailUseCase]
        QPA[QuarkPanApi - /get_share_detail]
        
        SDS --> SDVM
        SDVM --> GSD
        GSD --> QPA
    end

    subgraph 转存流程
        TF[TransferFileUseCase]
        TS[TransferStructureUseCase]
        QPA2[QuarkPanApi - /api/transfer]
        
        SDVM --> TF
        SDVM --> TS
        TF --> QPA2
        TS --> QPA2
    end
```

### 10.3 媒体库浏览模块

- 通过 `/api/library/fs/list` 获取目录内容
- 点击文件夹进入子目录（携带path参数）
- 点击视频文件 → 获取下载链接 → 导航到播放页
- 支持路径导航面包屑（paths数组）
- 支持AI智能排序（长按/菜单触发）

---

## 11. Application 与 Hilt 配置

```kotlin
// QuarkVedioApp.kt
@HiltAndroidApp
class QuarkVedioApp : Application() {
    // Hilt入口点
    // 可在此初始化全局配置
}

// MainActivity.kt
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuarkVedioTheme {
                QuarkVedioNavGraph()  // 主导航图
            }
        }
    }
}
```

---

## 12. 实现步骤清单

1. **配置构建依赖** - 更新 `libs.versions.toml`、根 `build.gradle.kts`、`app/build.gradle.kts`，添加所有新依赖和插件
2. **搭建基础架构层** - 创建 `QuarkVedioApp`、DI模块、OkHttp/Retrofit配置、CookieJar实现、DataStore配置
3. **实现 Data 层** - 定义所有 API Service 接口、请求/响应数据模型、DTO对象、Repository实现类
4. **实现 Domain 层** - 定义领域模型、Repository接口、所有UseCase类
5. **实现 UI 导航体系** - 定义Screen路由、NavGraph、BottomNavBar、认证守卫逻辑
6. **实现认证流程** - LoginScreen/RegisterScreen 及对应 ViewModel、Session管理
7. **实现首页** - HomeScreen 显示最近浏览和快捷入口
8. **实现搜索模块** - SearchScreen + ShareDetailScreen + 转存功能
9. **实现媒体库模块** - LibraryScreen 文件浏览 + 目录导航
10. **实现视频播放** - PlayerScreen + ExoPlayer集成 + 播放控制UI
11. **实现任务管理** - TaskListScreen + AddTaskScreen + SSE日志查看
12. **实现设置页面** - SettingsScreen + 服务器配置 + 退出登录
13. **实现共享UI组件** - 各Screen中抽出的通用组件

---

## 13. AndroidManifest 更新要点

```xml
<!-- 需要添加的权限 -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- Application类 -->
<application
    android:name=".QuarkVedioApp"
    ...>
    
<!-- 网络安全配置 - 允许明文HTTP（开发阶段） -->
android:networkSecurityConfig="@xml/network_security_config"
```

---

## 14. 注意事项与设计决策

1. **Cookie vs Token认证**：后端使用Cookie/Session，需在OkHttp层面管理Cookie持久化，而非在Retrofit层面添加Header
2. **SSE处理**：Retrofit不原生支持SSE，需直接使用OkHttp发起请求，通过Flow将日志事件推送到ViewModel
3. **登录接口特殊性**：登录/注册接口返回302重定向而非JSON，需要特殊处理——通过检查Cookie是否设置来判断登录成功
4. **BaseUrl动态配置**：服务器地址可在设置页配置，需通过`BaseUrlInterceptor`动态替换请求URL的host部分
5. **视频缓存策略**：ExoPlayer支持边播边缓存，后续可考虑添加离线缓存功能
6. **错误处理统一化**：所有API响应遵循 `{success, data, message}` 格式，可创建统一的Response解析器
7. **Compose单一Activity**：整个App只有一个MainActivity，所有页面通过Navigation Compose管理