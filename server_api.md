以下是生成的 API 使用说明文档，采用 Markdown 格式：

# Quark-Auto-Save API 使用说明

## 1. 概述

- **基础 URL**: `http://<HOST>:<PORT>` (默认端口 5005)
- **认证方式**: 基于 Session 的登录认证。除公开接口外，大部分 API 请求需携带登录后的 Cookie。
- **数据格式**: 请求与响应数据主要为 JSON 格式。

---

## 2. 用户与认证接口

### 2.1 用户登录
用户登录接口，成功后会设置 Session。

- **URL**: `/login`
- **Method**: `POST`
- **Content-Type**: `application/x-www-form-urlencoded`
- **权限**: 公开

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | string | 是 | 用户名 |
| password | string | 是 | 密码 |

**响应**:
- 成功：重定向至首页 (`/`)。
- 失败：返回登录页面并提示错误信息。

### 2.2 用户注册
通过邀请码注册新用户。

- **URL**: `/register`
- **Method**: `POST`
- **Content-Type**: `application/x-www-form-urlencoded`
- **权限**: 公开

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | string | 是 | 用户名 |
| password | string | 是 | 密码 |
| confirm_password | string | 是 | 确认密码 |
| invite_code | string | 是 | 邀请码 |

**响应**:
- 成功：重定向至登录页。
- 失败：返回注册页面并提示错误。

### 2.3 退出登录
清除用户 Session。

- **URL**: `/logout`
- **Method**: `GET`
- **权限**: 登录用户

**响应**: 重定向至登录页。

### 2.4 获取公共配置
获取前端页面所需的基础配置信息。

- **URL**: `/api/public_config`
- **Method**: `GET`
- **权限**: 登录用户

**响应示例**:
```json
{
    "success": true,
    "data": {
        "version": "v1.0.0",
        "save_path_default": "/",
        "is_admin": false,
        "username": "user1"
    }
}
```

---

## 3. 系统配置管理接口

### 3.1 获取管理员配置
获取系统的完整配置信息。

- **URL**: `/api/admin/config`
- **Method**: `GET`
- **权限**: 管理员

**响应示例**:
```json
{
    "success": true,
    "data": {
        "cookie": ["..." ],
        "tasklist": [...],
        "api_token": "generated_token...",
        "task_plugins_config_default": {}
        // 其他配置项...
    }
}
```

### 3.2 更新配置
更新系统配置，采用深度合并策略。

- **URL**: `/update`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求示例**:
```json
{
    "crontab": "0 8 * * *",
    "plugins": {
        "alist": { "url": "http://localhost:5244" }
    }
}
```

**响应示例**:
```json
{
    "success": true,
    "message": "配置更新成功"
}
```

---

## 4. 任务管理接口

### 4.1 添加任务
添加一个新的自动转存任务。

- **URL**: `/api/add_task`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| taskname | string | 是 | 任务名称 |
| shareurl | string | 是 | 分享链接 |
| savepath | string | 是 | 保存路径 |
| addition | object | 否 | 插件配置 (默认使用系统默认配置) |

**响应示例**:
```json
{
    "success": true,
    "code": 0,
    "message": "任务添加成功",
    "data": { /* 任务详情对象 */ }
}
```

### 4.2 手动运行任务
立即触发任务执行，通过 Server-Sent Events (SSE) 流式返回日志。

- **URL**: `/run_script_now`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| tasklist | array | 否 | 指定运行的任务列表，为空则运行所有 |
| quark_test | boolean | 否 | 是否启用测试模式 |

**响应**:
- Content-Type: `text/event-stream`
- 数据格式: `data: [日志内容]\n\n`

### 4.3 获取任务建议 (资源搜索)
聚合搜索网络资源。

- **URL**: `/task_suggestions`
- **Method**: `GET`
- **权限**: 登录用户

**Query Parameters**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| q | string | 是 | 搜索关键词 |
| d | string | 否 | 深度搜索标识 ("1" 为开启) |

**响应示例**:
```json
{
    "success": true,
    "data": [
        {
            "shareurl": "https://pan.quark.cn/s/...",
            "datetime": "2023-10-01",
            // 其他资源信息...
        }
    ]
}
```

---

## 5. 夸克网盘操作接口

### 5.1 获取分享详情
解析分享链接，获取文件列表及 stoken。

- **URL**: `/get_share_detail`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| shareurl | string | 是 | 分享链接 |
| task | object | 否 | 任务对象，用于文件名正则预览 |
| magic_regex | object | 否 | 正则规则对象 |

**响应示例**:
```json
{
    "success": true,
    "data": {
        "list": [ /* 文件列表 */ ],
        "stoken": "xxx",
        "pwd_id": "xxx",
        "paths": [ /* 路径信息 */ ]
    }
}
```

### 5.2 浏览网盘目录
获取用户网盘指定路径下的文件列表。

- **URL**: `/get_savepath_detail`
- **Method**: `GET`
- **权限**: 登录用户

**Query Parameters**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| path | string | 否 | 浏览路径 (如 `/视频`) |
| fid | string | 否 | 文件夹ID (若未传 path 则使用此ID) |

**响应示例**:
```json
{
    "success": true,
    "data": {
        "list": [ /* 文件/文件夹列表 */ ],
        "paths": [ /* 路径层级数组 */ ]
    }
}
```

### 5.3 转存文件 (简单)
将分享文件的选定内容转存到网盘。

- **URL**: `/api/transfer`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| fids | array | 是 | 文件ID数组 |
| fid_tokens | array | 是 | 对应的Token数组 |
| stoken | string | 是 | 分享凭证 |
| pwd_id | string | 是 | 分享ID |
| save_path | string | 是 | 保存路径 |

**响应示例**:
```json
{
    "success": true,
    "message": "Successfully transferred 5 items."
}
```

### 5.4 转存文件 (保留目录结构)
转存文件并保持原有的层级结构。

- **URL**: `/api/transfer_with_structure`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| items | array | 是 | 需转存的文件对象数组 |
| stoken | string | 是 | 分享凭证 |
| pwd_id | string | 是 | 分享ID |
| base_save_path | string | 是 | 根保存路径 |

**响应示例**:
```json
{
    "success": true,
    "message": "成功转存 1 个项目。"
}
```

### 5.5 删除文件
删除网盘中的单个文件。

- **URL**: `/delete_file`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| fid | string | 是 | 文件或文件夹ID |

---

## 6. Alist 库管理接口

### 6.1 获取存储信息
获取 Alist 中挂载的 Quark 存储信息。

- **URL**: `/api/library/storage_info`
- **Method**: `GET`
- **权限**: 登录用户

**响应示例**:
```json
{
    "success": true,
    "data": {
        "storage": { /* Quark 存储驱动详情 */ }
    }
}
```

### 6.2 获取文件列表
列出文件，支持直接查询夸克网盘数据并可选刷新 Alist 缓存。

- **URL**: `/api/library/fs/list`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| path | string | 是 | 路径 |
| refresh | boolean | 否 | 是否异步刷新 Alist 缓存 |

**响应示例**:
```json
{
    "success": true,
    "data": {
        "content": [ /* 文件列表 */ ],
        "total": 10,
        "provider": "QuarkDirect"
    }
}
```

### 6.3 获取文件信息
获取单个文件的详细信息。

- **URL**: `/api/library/fs/get`
- **Method**: `POST`
- **权限**: 登录用户

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| path | string | 是 | 文件完整路径 |
| password | string | 否 | 访问密码 |

### 6.4 获取下载链接
获取文件的直链下载地址。

- **URL**: `/api/library/fs/download`
- **Method**: `GET` 或 `POST`
- **权限**: 登录用户

**请求参数** (GET 传参或 POST JSON):

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| path | string | 是 | 文件路径 |

**响应示例**:
```json
{
    "success": true,
    "data": {
        "download_url": "https://..."
    }
}
```

### 6.5 批量删除文件
通过路径批量删除 Alist/夸克网盘中的文件。

- **URL**: `/api/library/fs/delete`
- **Method**: `POST`
- **权限**: 登录用户

**请求示例**:
```json
{
    "paths": [
        "/quark/视频/电影A.mp4",
        "/quark/视频/电影B.mkv"
    ]
}
```

**响应示例**:
```json
{
    "success": true,
    "message": "成功删除 2 个项目"
}
```

---

## 7. AI 辅助接口

### 7.1 AI 智能排序
根据文件名列表调用 AI 生成排序规则。

- **URL**: `/api/library/comprehensive-ai-sort`
- **Method**: `POST`
- **权限**: 登录用户
- **Content-Type**: `application/json`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| files | array | 是 | 文件名列表 |
| path | string | 否 | 当前路径上下文 |

**响应示例**:
```json
{
    "success": true,
    "data": {
        "analysis": "...",
        "sortingRules": [ /* 排序规则列表 */ ]
    }
}
```