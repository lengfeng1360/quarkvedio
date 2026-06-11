package com.somebody.quarkvedio.ui.screen.share

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.somebody.quarkvedio.domain.model.ShareInfo
import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.ui.component.EmptyView
import com.somebody.quarkvedio.ui.component.ErrorView
import com.somebody.quarkvedio.ui.component.LoadingIndicator
import com.somebody.quarkvedio.ui.component.PathBreadcrumb
import com.somebody.quarkvedio.ui.component.formatFileSize
import com.somebody.quarkvedio.ui.navigation.Screen
import com.somebody.quarkvedio.ui.state.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareDetailScreen(
    shareUrl: String,
    navController: NavController,
    viewModel: ShareDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(shareUrl) {
        viewModel.loadShareDetail(shareUrl)
    }

    LaunchedEffect(uiState.transferSuccessMessage) {
        uiState.transferSuccessMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearTransferSuccessMessage()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("分享详情", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.shareDetailState) {
                UiState.Idle -> {}
                UiState.Loading -> { LoadingIndicator() }
                is UiState.Error -> {
                    ErrorView(
                        message = (uiState.shareDetailState as UiState.Error).message,
                        onRetry = { viewModel.loadShareDetail(shareUrl) }
                    )
                }
                is UiState.Success -> {
                    val shareInfo = (uiState.shareDetailState as UiState.Success<ShareInfo>).data
                    ShareDetailContent(
                        shareInfo = shareInfo,
                        selectedFiles = uiState.selectedFiles,
                        selectedSavePath = uiState.selectedSavePath,
                        transferState = uiState.transferState,
                        onFileSelect = { viewModel.toggleFileSelection(it) },
                        onTransferClick = { viewModel.transferFiles() },
                        onSelectPathClick = { viewModel.toggleSavePathDialog(true) },
                        onDirectoryClick = { file ->
                            shareInfo.fileList.filter { it.isDir && it.name == file.name }
                                .forEach { viewModel.toggleFileSelection(it) }
                        }
                    )
                }
            }

            if (uiState.showSavePathDialog) {
                SavePathDialog(
                    savePathState = uiState.savePathState,
                    currentPath = uiState.currentBrowsePath,
                    selectedPath = uiState.selectedSavePath,
                    onPathSelect = { viewModel.selectSavePath(it) },
                    onBrowsePath = { viewModel.loadSavePaths(it) },
                    onDismiss = { viewModel.toggleSavePathDialog(false) }
                )
            }
        }
    }
}

@Composable
fun ShareDetailContent(
    shareInfo: ShareInfo,
    selectedFiles: Set<VideoFile>,
    selectedSavePath: String,
    transferState: UiState<Boolean>,
    onFileSelect: (VideoFile) -> Unit,
    onTransferClick: () -> Unit,
    onSelectPathClick: () -> Unit,
    onDirectoryClick: (VideoFile) -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (shareInfo.paths.isNotEmpty()) {
            PathBreadcrumb(
                paths = shareInfo.paths.map { it.path },
                onPathClick = { }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (shareInfo.fileList.isEmpty()) {
                item {
                    EmptyView(message = "分享中没有文件")
                }
            } else {
                items(shareInfo.fileList) { file ->
                    FileSelectItem(
                        file = file,
                        isSelected = file in selectedFiles,
                        onSelect = { onFileSelect(file) },
                        onDirectoryClick = { onDirectoryClick(file) }
                    )
                }
            }
        }

        // 底部操作栏
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "保存路径：",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = selectedSavePath.ifEmpty { "未选择" },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selectedSavePath.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                        color = if (selectedSavePath.isEmpty()) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onSelectPathClick,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(
                            Icons.Outlined.Folder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("选择")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onTransferClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = MaterialTheme.shapes.medium,
                    enabled = selectedFiles.isNotEmpty() && selectedSavePath.isNotEmpty() &&
                            transferState !is UiState.Loading
                ) {
                    if (transferState is UiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("转存中...")
                    } else {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("转存 ${selectedFiles.size} 个文件")
                    }
                }
            }
        }
    }
}

@Composable
fun FileSelectItem(
    file: VideoFile,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDirectoryClick: () -> Unit = {}
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "file_select_color"
    )

    ListItem(
        headlineContent = {
            Text(file.name, style = MaterialTheme.typography.bodyLarge)
        },
        supportingContent = {
            if (!file.isDir && file.size > 0) {
                Text(
                    formatFileSize(file.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (file.isDir) {
                Text(
                    "文件夹",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        leadingContent = {
            Icon(
                imageVector = if (file.isDir) Icons.Outlined.Folder else Icons.Outlined.VideoFile,
                contentDescription = null,
                tint = if (file.isDir) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
            )
        },
        trailingContent = {
            if (file.isDir) {
                IconButton(onClick = onDirectoryClick) {
                    Icon(
                        Icons.Rounded.PlayCircle,
                        contentDescription = "展开",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onSelect() }
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .background(containerColor)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavePathDialog(
    savePathState: UiState<com.somebody.quarkvedio.domain.model.SavePath>,
    currentPath: String?,
    selectedPath: String,
    onPathSelect: (String) -> Unit,
    onBrowsePath: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val pathParts = remember(currentPath) {
        if (currentPath.isNullOrBlank() || currentPath == "/") {
            listOf("/")
        } else {
            listOf("/") + currentPath.trim('/').split("/")
        }
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择保存路径", fontWeight = FontWeight.SemiBold) },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                when (savePathState) {
                    UiState.Idle, UiState.Loading -> { LoadingIndicator() }
                    is UiState.Error -> {
                        ErrorView(
                            message = (savePathState as UiState.Error).message,
                            onRetry = { onBrowsePath(currentPath) }
                        )
                    }
                    is UiState.Success -> {
                        val savePath = (savePathState as UiState.Success<com.somebody.quarkvedio.domain.model.SavePath>).data
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                pathParts.forEachIndexed { index, part ->
                                    val displayText = if (index == 0) "根目录" else part
                                    TextButton(
                                        onClick = {
                                            val targetPath = if (index == 0) "/" else {
                                                "/" + pathParts.subList(1, index + 1).joinToString("/")
                                            }
                                            onBrowsePath(targetPath)
                                        },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                    ) {
                                        Text(
                                            text = displayText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (index == pathParts.lastIndex) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    if (index < pathParts.lastIndex) {
                                        Text("/", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            Text(
                                text = "当前路径：${currentPath ?: "/"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            LazyColumn {
                                items(savePath.fileList) { folder ->
                                    val folderPath = if (currentPath.isNullOrEmpty() || currentPath == "/") {
                                        "/${folder.name}"
                                    } else if (currentPath.endsWith("/")) {
                                        "$currentPath${folder.name}"
                                    } else {
                                        "$currentPath/${folder.name}"
                                    }
                                    ListItem(
                                        headlineContent = { Text(folder.name) },
                                        leadingContent = {
                                            Icon(
                                                Icons.Outlined.Folder,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        trailingContent = {
                                            if (folderPath == selectedPath) {
                                                Icon(
                                                    Icons.Outlined.CheckCircle,
                                                    contentDescription = "已选择",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (folder.isDir) {
                                                    onBrowsePath(folderPath)
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onPathSelect(currentPath ?: "/")
                onDismiss()
            }) {
                Text("选择当前路径")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
