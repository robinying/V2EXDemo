package com.robin.v2exdemo.ui.compose.screen

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeviceHub
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.robin.v2exdemo.R
import com.robin.v2exdemo.ui.compose.component.LocalSnackbarHostState
import kotlinx.coroutines.launch

private const val EXIT_INTERVAL_MS = 2000L

private data class MainTab(
    @param:StringRes val titleRes: Int,
    val icon: ImageVector
)

private val mainTabs = listOf(
    MainTab(R.string.table_hot, Icons.Rounded.LocalFireDepartment),
    MainTab(R.string.table_latest, Icons.Rounded.NewReleases),
    MainTab(R.string.table_node, Icons.Rounded.DeviceHub)
)

/**
 * 主界面：Material3 顶栏 + 底部导航 + 可滑动分页。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onOpenWeb: (url: String, title: String) -> Unit,
    onOpenUiList: () -> Unit,
    onOpenGlDemo: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { mainTabs.size })
    var exitTime by remember { mutableLongStateOf(0L) }
    var menuExpanded by remember { mutableStateOf(false) }
    val currentPage = pagerState.currentPage

    BackHandler {
        val now = System.currentTimeMillis()
        if (now - exitTime > EXIT_INTERVAL_MS) {
            exitTime = now
            scope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.press_again_to_exit)
                )
            }
        } else {
            onFinish()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    AnimatedContent(
                        targetState = currentPage,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "mainTitle"
                    ) { page ->
                        Text(stringResource(mainTabs[page].titleRes))
                    }
                },
                actions = {
                    if (currentPage == mainTabs.lastIndex) {
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = stringResource(R.string.more_actions)
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_custom_view)) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Widgets, contentDescription = null)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenUiList()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_opengl_demo)) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.ViewInAr,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenGlDemo()
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                mainTabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = currentPage == index,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null
                            )
                        },
                        label = { Text(stringResource(tab.titleRes)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { page ->
            when (page) {
                0 -> HotRoute(onOpenWeb = onOpenWeb)
                1 -> LatestRoute(onOpenWeb = onOpenWeb)
                else -> NodeRoute(onOpenWeb = onOpenWeb)
            }
        }
    }
}
