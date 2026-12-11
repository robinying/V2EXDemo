package com.robin.v2exdemo.ui.compose.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.robin.v2exdemo.data.model.bean.NodeInfo
import com.robin.v2exdemo.ui.compose.component.EmptyState
import com.robin.v2exdemo.ui.compose.component.ErrorState
import com.robin.v2exdemo.ui.compose.component.LoadingState
import com.robin.v2exdemo.ui.compose.component.LocalSnackbarHostState
import com.robin.v2exdemo.ui.compose.component.NodeCard
import com.robin.v2exdemo.viewmodel.NodeUiState
import com.robin.v2exdemo.viewmodel.ShowViewModel

/** 节点页入口，负责首次加载并与 ViewModel 对接。 */
@Composable
fun NodeRoute(onOpenWeb: (url: String, title: String) -> Unit) {
    val viewModel: ShowViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        if (!state.loaded && !state.isLoading) {
            viewModel.refresh()
        }
    }
    NodePage(
        state = state,
        onRefresh = viewModel::refresh,
        onErrorShown = viewModel::consumeError,
        onOpenWeb = onOpenWeb
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NodePage(
    state: NodeUiState,
    onRefresh: () -> Unit,
    onErrorShown: () -> Unit,
    onOpenWeb: (url: String, title: String) -> Unit
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val errorMessage = state.errorMessage
    LaunchedEffect(errorMessage, state.nodes.isEmpty()) {
        if (errorMessage != null && state.nodes.isNotEmpty()) {
            snackbarHostState.showSnackbar(errorMessage)
            onErrorShown()
        }
    }

    if (state.nodes.isEmpty() && (state.isLoading || !state.loaded)) {
        LoadingState()
        return
    }

    PullToRefreshBox(
        isRefreshing = state.isLoading && state.nodes.isNotEmpty(),
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.nodes.isEmpty() && errorMessage != null -> {
                ErrorState(errorMessage = errorMessage, onRetry = onRefresh)
            }

            state.nodes.isEmpty() -> {
                EmptyState(onRetry = onRefresh)
            }

            else -> {
                val orderedNodes = ShowViewModel.NODE_NAMES.mapNotNull { name ->
                    state.nodes[name]?.let { name to it }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = orderedNodes,
                        key = { (name, _) -> name }
                    ) { (name, node) ->
                        NodeCard(
                            fallbackName = name.replaceFirstChar { it.uppercase() },
                            node = node,
                            onClick = { openNode(node, name, onOpenWeb) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

private fun openNode(
    node: NodeInfo,
    fallbackName: String,
    onOpenWeb: (url: String, title: String) -> Unit
) {
    val url = node.url ?: return
    onOpenWeb(url, node.title?.takeIf { it.isNotBlank() } ?: fallbackName)
}
