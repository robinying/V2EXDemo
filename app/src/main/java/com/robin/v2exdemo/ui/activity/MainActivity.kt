package com.robin.v2exdemo.ui.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.robin.v2exdemo.R
import com.robin.v2exdemo.ui.compose.AppNavHost
import com.robin.v2exdemo.ui.compose.component.LocalSnackbarHostState
import com.robin.v2exdemo.ui.theme.V2EXTheme
import me.hgj.jetpackmvvm.network.manager.NetworkStateManager
import androidx.compose.foundation.layout.Box

/**
 * 应用主界面容器，承载 Compose 导航图并监听网络状态。
 */
class MainActivity : ComponentActivity() {

    private val networkMessage = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NetworkStateManager.instance.mNetworkStateCallback.observe(this) { netState ->
            networkMessage.value = if (netState.isSuccess) {
                getString(R.string.network_connected)
            } else {
                getString(R.string.network_disconnected)
            }
        }
        setContent {
            V2EXTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val message = networkMessage.value
                LaunchedEffect(message) {
                    if (message != null) {
                        snackbarHostState.showSnackbar(message)
                        networkMessage.value = null
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    CompositionLocalProvider(
                        LocalSnackbarHostState provides snackbarHostState
                    ) {
                        AppNavHost(onFinish = ::finish)
                    }
                }
            }
        }
    }
}
