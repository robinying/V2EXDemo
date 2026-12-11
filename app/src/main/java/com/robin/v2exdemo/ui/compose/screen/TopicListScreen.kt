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
import com.robin.v2exdemo.ui.compose.component.EmptyState
import com.robin.v2exdemo.ui.compose.component.ErrorState
import com.robin.v2exdemo.ui.compose.component.LoadingState
import com.robin.v2exdemo.ui.compose.component.LocalSnackbarHostState
import com.robin.v2exdemo.ui.compose.component.TopicCard
import com.robin.v2exdemo.viewmodel.HotViewModel
import com.robin.v2exdemo.viewmodel.LatestViewModel
import com.robin.v2exdemo.viewmodel.TopicListUiState

/** 热门主题。 */
@Composable
fun HotRoute(onOpenWeb: (url: String, title: String) -> Unit) {
    val viewModel: HotViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        if (!state.loaded && !state.isLoading) {
            viewModel.refresh()
        }
    }
    TopicListPage(
        state = state,
        onRefresh = { viewModel.refresh(isUserTriggered = true) },
        onErrorShown = viewModel::consumeError,
        onOpenWeb = onOpenWeb
    )
}

/** 最新主题。 */
@Composable
fun LatestRoute(onOpenWeb: (url: String, title: String) -> Unit) {
    val viewModel: LatestViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        if (!state.loaded && !state.isLoading) {
            viewModel.refresh()
        }
    }
    TopicListPage(
        state = state,
        onRefresh = { viewModel.refresh(isUserTriggered = true) },
        onErrorShown = viewModel::consumeError,
        onOpenWeb = onOpenWeb
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopicListPage(
    state: TopicListUiState,
    onRefresh: () -> Unit,
    onErrorShown: () -> Unit,
    onOpenWeb: (url: String, title: String) -> Unit
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val errorMessage = state.errorMessage
    LaunchedEffect(errorMessage, state.topics.isEmpty()) {
        if (errorMessage != null && state.topics.isNotEmpty()) {
            snackbarHostState.showSnackbar(errorMessage)
            onErrorShown()
        }
    }

    if (state.topics.isEmpty() && (state.isLoading || !state.loaded)) {
        LoadingState()
        return
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.topics.isEmpty() && errorMessage != null -> {
                ErrorState(errorMessage = errorMessage, onRetry = onRefresh)
            }

            state.topics.isEmpty() -> {
                EmptyState(onRetry = onRefresh)
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = state.topics,
                        key = { topic ->
                            topic.id ?: topic.url ?: topic.title ?: topic.hashCode()
                        }
                    ) { topic ->
                        TopicCard(
                            topic = topic,
                            onClick = {
                                topic.url?.let { url ->
                                    onOpenWeb(url, topic.title.orEmpty())
                                }
                            },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}
