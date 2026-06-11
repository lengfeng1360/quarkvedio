package com.somebody.quarkvedio.ui.screen.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.somebody.quarkvedio.ui.component.EmptyView
import com.somebody.quarkvedio.ui.component.ErrorView
import com.somebody.quarkvedio.ui.component.FileItemRow
import com.somebody.quarkvedio.ui.component.LoadingIndicator
import com.somebody.quarkvedio.ui.component.PathBreadcrumb
import com.somebody.quarkvedio.ui.navigation.Screen
import com.somebody.quarkvedio.ui.state.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    navController: NavController,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState.fileList is UiState.Idle) {
            viewModel.loadFiles("/")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            navController.navigate(Screen.Player.createRoute(event.filePath, event.fileName))
        }
    }

    // AI 排序对话框
    if (uiState.aiSortResult !is UiState.Idle) {
        AlertDialog(
            onDismissRequest = { viewModel.clearAiSortResult() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI 智能排序分析", fontWeight = FontWeight.SemiBold)
                }
            },
            text = {
                when (uiState.aiSortResult) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Success -> {
                        Text(
                            text = (uiState.aiSortResult as UiState.Success<String>).data,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is UiState.Error -> {
                        Text(
                            text = (uiState.aiSortResult as UiState.Error).message,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    else -> {}
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearAiSortResult() }) {
                    Text("确定")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    if (uiState.currentPath != "/") {
                        IconButton(onClick = { viewModel.goBack() }) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "返回")
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.performAiSort() },
                        enabled = !uiState.isAiSorting && uiState.fileList is UiState.Success
                    ) {
                        if (uiState.isAiSorting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = "AI 排序")
                        }
                    }
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.currentPath != "/" && uiState.pathStack.isNotEmpty()) {
                PathBreadcrumb(
                    paths = uiState.pathStack,
                    onPathClick = { index ->
                        val targetPath = if (index == 0) {
                            "/"
                        } else {
                            "/" + uiState.pathStack.subList(0, index + 1).joinToString("/")
                        }
                        viewModel.loadFiles(targetPath)
                    }
                )
            }

            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                when (uiState.fileList) {
                    UiState.Loading -> {
                        LoadingIndicator()
                    }
                    is UiState.Error -> {
                        ErrorView(
                            message = (uiState.fileList as UiState.Error).message,
                            onRetry = { viewModel.refresh() }
                        )
                    }
                    is UiState.Success -> {
                        val fsListResult = (uiState.fileList as UiState.Success<com.somebody.quarkvedio.domain.repository.FsListResult>).data
                        if (fsListResult.content.isEmpty()) {
                            EmptyView(message = "此目录为空", subtitle = "当前文件夹没有任何文件")
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                items(fsListResult.content) { file ->
                                    FileItemRow(
                                        file = file,
                                        onClick = { viewModel.enterDirectory(file) }
                                    )
                                }
                            }
                        }
                    }
                    UiState.Idle -> {}
                }
            }
        }
    }
}
