package com.robin.v2exdemo.ui.compose.screen

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.just.agentweb.AgentWeb
import com.robin.v2exdemo.R
import com.robin.v2exdemo.ui.compose.component.LocalSnackbarHostState
import kotlinx.coroutines.launch

/**
 * 应用内网页浏览。WebView 由 AgentWeb 创建并通过 AndroidView 嵌入 Compose。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebScreen(
    url: String,
    title: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    var agentWeb by remember { mutableStateOf<AgentWeb?>(null) }
    val currentAgentWeb by rememberUpdatedState(agentWeb)

    fun goBack() {
        val web = agentWeb
        if (web != null && web.webCreator.webView.canGoBack()) {
            web.webCreator.webView.goBack()
        } else {
            onBack()
        }
    }

    BackHandler { goBack() }

    DisposableEffect(lifecycleOwner, agentWeb) {
        val web = agentWeb
        if (web == null) {
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> web.webLifeCycle.onResume()
                    Lifecycle.Event.ON_PAUSE -> web.webLifeCycle.onPause()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    DisposableEffect(Unit) {
        onDispose { currentAgentWeb?.webLifeCycle?.onDestroy() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title.ifBlank { url },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { goBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { agentWeb?.urlLoader?.reload() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.action_refresh)
                        )
                    }
                    IconButton(
                        onClick = {
                            openInBrowser(context, url) { message ->
                                scope.launch { snackbarHostState.showSnackbar(message) }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInBrowser,
                            contentDescription = stringResource(R.string.action_open_browser)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            factory = { viewContext ->
                FrameLayout(viewContext).also { container ->
                    val web = AgentWeb.with(activity)
                        .setAgentWebParent(
                            container,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                        .useDefaultIndicator()
                        .createAgentWeb()
                        .ready()
                        .go(url)
                    // 页面内容由服务端下发，关闭本地文件访问，避免读取应用私有数据
                    web.webCreator.webView.settings.apply {
                        allowFileAccess = false
                        allowContentAccess = false
                        @Suppress("DEPRECATION")
                        allowFileAccessFromFileURLs = false
                        @Suppress("DEPRECATION")
                        allowUniversalAccessFromFileURLs = false
                    }
                    agentWeb = web
                }
            },
            onRelease = { }
        )
    }
}

/**
 * 使用系统浏览器打开页面，仅允许 http/https，避免 intent:// 等协议被利用。
 */
private fun openInBrowser(context: Context, url: String, onError: (String) -> Unit) {
    val uri = Uri.parse(url)
    if (uri.scheme != "http" && uri.scheme != "https") {
        onError(context.getString(R.string.unsupported_link))
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        onError(context.getString(R.string.open_browser_failed))
    }
}

private fun Context.findActivity(): Activity {
    var current: Context = this
    while (true) {
        when (current) {
            is Activity -> return current
            is ContextWrapper -> current = current.baseContext
            else -> error("WebScreen 需要 Activity 上下文")
        }
    }
}
