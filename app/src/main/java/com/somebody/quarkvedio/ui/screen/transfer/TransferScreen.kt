package com.somebody.quarkvedio.ui.screen.transfer

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.somebody.quarkvedio.domain.model.VideoFile
import com.somebody.quarkvedio.ui.component.ErrorView
import com.somebody.quarkvedio.ui.component.formatFileSize

@Composable
fun TransferScreen(
    shareUrl: String,
    navController: NavController,
    viewModel: TransferViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(shareUrl) {
        if (shareUrl.isNotBlank()) {
            viewModel.updateInputUrl(shareUrl)
            viewModel.parseShareUrl(shareUrl)
        }
    }

    LaunchedEffect(uiState.transferResult) {
        uiState.transferResult?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // 分享链接输入
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "解析分享链接",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = uiState.inputUrl,
                        onValueChange = { viewModel.updateInputUrl(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("粘贴分享链接 (如 https://pan.quark.cn/s/xxx)") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        enabled = !uiState.isLoading
                    )
                    Button(
                        onClick = { viewModel.parseShareUrl(uiState.inputUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = MaterialTheme.shapes.medium,
                        enabled = uiState.inputUrl.isNotBlank() && !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("解析并获取")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 文件列表
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "文件列表",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (uiState.fileList.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = uiState.fileList.all { it.fid in uiState.selectedItems },
                                    onCheckedChange = { viewModel.toggleAllSelection() }
                                )
                                Text("全选", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    when {
                        uiState.isLoading && uiState.fileList.isEmpty() -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        uiState.fileList.isEmpty() && !uiState.isLoading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    "输入分享链接并点击解析",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        else -> {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(uiState.fileList, key = { it.fid ?: it.name }) { file ->
                                    FileTreeItem(
                                        file = file,
                                        depth = 0,
                                        isExpanded = file.fid in uiState.expandedDirs,
                                        isSelected = file.fid in uiState.selectedItems,
                                        childFiles = uiState.childFiles[file.fid] ?: emptyList(),
                                        expandedDirs = uiState.expandedDirs,
                                        selectedItems = uiState.selectedItems,
                                        childFilesMap = uiState.childFiles,
                                        onExpand = { viewModel.toggleDirectory(it) },
                                        onSelect = { viewModel.toggleSelection(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 底部操作区
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.savePath,
                        onValueChange = { viewModel.setSavePath(it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("保存到") },
                        placeholder = { Text("/ (根目录) 或 /我的文件夹") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )

                    Button(
                        onClick = { viewModel.transfer() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = MaterialTheme.shapes.medium,
                        enabled = uiState.hasSelection && !uiState.isTransferring,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (uiState.isTransferring) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("转存中...")
                        } else {
                            Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("转存 ${uiState.selectedCount} 个文件")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FileTreeItem(
    file: VideoFile,
    depth: Int,
    isExpanded: Boolean,
    isSelected: Boolean,
    childFiles: List<VideoFile>,
    expandedDirs: Set<String>,
    selectedItems: Set<String>,
    childFilesMap: Map<String, List<VideoFile>>,
    onExpand: (VideoFile) -> Unit,
    onSelect: (VideoFile) -> Unit
) {
    Column(modifier = Modifier.animateContentSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (file.isDir) onExpand(file) else onSelect(file)
                }
                .padding(start = (16 + depth * 20).dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onSelect(file) }
            )

            if (file.isDir) {
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ArrowDropDown else Icons.Rounded.ArrowRight,
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onExpand(file) },
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.width(20.dp))
            }

            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = if (file.isDir) Icons.Outlined.Folder else Icons.Outlined.InsertDriveFile,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (file.isDir) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = file.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (!file.isDir && file.size > 0) {
                Text(
                    text = formatFileSize(file.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isExpanded && file.isDir) {
            if (childFiles.isEmpty()) {
                Text(
                    text = "加载中...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = ((20 + depth * 20) + 48).dp, top = 4.dp, bottom = 4.dp)
                )
            } else {
                childFiles.forEach { child ->
                    FileTreeItem(
                        file = child,
                        depth = depth + 1,
                        isExpanded = child.fid in expandedDirs,
                        isSelected = child.fid in selectedItems,
                        childFiles = childFilesMap[child.fid] ?: emptyList(),
                        expandedDirs = expandedDirs,
                        selectedItems = selectedItems,
                        childFilesMap = childFilesMap,
                        onExpand = onExpand,
                        onSelect = onSelect
                    )
                }
            }
        }
    }
}
