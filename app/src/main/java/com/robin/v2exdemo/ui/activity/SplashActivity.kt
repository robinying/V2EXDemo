package com.robin.v2exdemo.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.robin.v2exdemo.ui.compose.screen.SplashScreen
import com.robin.v2exdemo.ui.theme.V2EXTheme

/**
 * 启动页。动画结束后进入主界面，重复触发只跳转一次。
 */
class SplashActivity : ComponentActivity() {

    private var navigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            V2EXTheme {
                SplashScreen(onFinished = ::goNext)
            }
        }
    }

    private fun goNext() {
        if (navigated || isFinishing || isDestroyed) {
            return
        }
        navigated = true
        startActivity(Intent(this@SplashActivity, MainActivity::class.java))
        finish()
    }
}
