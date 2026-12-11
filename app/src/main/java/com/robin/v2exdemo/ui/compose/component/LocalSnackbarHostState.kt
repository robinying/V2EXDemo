package com.robin.v2exdemo.ui.compose.component

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 全局 Snackbar 宿主。由 Activity 创建，各页面 Scaffold 负责渲染，
 * 这样全局提示与页面内提示共用同一个队列。
 */
val LocalSnackbarHostState = staticCompositionLocalOf<SnackbarHostState> {
    error("LocalSnackbarHostState 未提供")
}
