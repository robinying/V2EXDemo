package com.robin.v2exdemo.ui.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cat.ereza.customactivityoncrash.CustomActivityOnCrash
import com.robin.v2exdemo.BuildConfig
import com.robin.v2exdemo.ui.compose.screen.ErrorScreen
import com.robin.v2exdemo.ui.theme.V2EXTheme

/**
 * 全局崩溃拦截页，提供重启入口与调试堆栈信息。
 */
class ErrorActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val config = CustomActivityOnCrash.getConfigFromIntent(intent)
        val stackTrace = if (BuildConfig.DEBUG) {
            CustomActivityOnCrash.getStackTraceFromIntent(intent)
        } else {
            null
        }
        setContent {
            V2EXTheme {
                ErrorScreen(
                    stackTrace = stackTrace,
                    onRestart = {
                        if (config != null) {
                            CustomActivityOnCrash.restartApplication(this, config)
                        } else {
                            finish()
                        }
                    }
                )
            }
        }
    }
}
