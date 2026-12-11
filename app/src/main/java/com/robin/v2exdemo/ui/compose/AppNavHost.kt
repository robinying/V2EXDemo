package com.robin.v2exdemo.ui.compose

import android.net.Uri
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.robin.v2exdemo.ui.compose.screen.AirHockeyScreen
import com.robin.v2exdemo.ui.compose.screen.BasicGraphScreen
import com.robin.v2exdemo.ui.compose.screen.GlDemoScreen
import com.robin.v2exdemo.ui.compose.screen.GlOneScreen
import com.robin.v2exdemo.ui.compose.screen.MainScreen
import com.robin.v2exdemo.ui.compose.screen.UiListScreen
import com.robin.v2exdemo.ui.compose.screen.WebScreen

/** 应用路由定义。 */
object AppRoutes {
    const val MAIN = "main"
    const val UI_LIST = "uiList"
    const val GL_DEMO = "glDemo"
    const val GL_ONE = "glOne?title={title}"
    const val AIR_HOCKEY = "airHockey?title={title}"
    const val BASIC_GRAPH = "basicGraph?title={title}"
    const val WEB = "web?url={url}&title={title}"

    fun glOne(title: String) = "glOne?title=${Uri.encode(title)}"

    fun airHockey(title: String) = "airHockey?title=${Uri.encode(title)}"

    fun basicGraph(title: String) = "basicGraph?title=${Uri.encode(title)}"

    fun web(url: String, title: String) =
        "web?url=${Uri.encode(url)}&title=${Uri.encode(title)}"
}

private val titleArguments = listOf(
    navArgument("title") {
        type = NavType.StringType
        defaultValue = ""
    }
)

private val webArguments = listOf(
    navArgument("url") {
        type = NavType.StringType
        defaultValue = ""
    },
    navArgument("title") {
        type = NavType.StringType
        defaultValue = ""
    }
)

/**
 * 全局导航图，所有页面均为 Compose 实现。
 */
@Composable
fun AppNavHost(onFinish: () -> Unit) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AppRoutes.MAIN,
        enterTransition = {
            slideInHorizontally(tween(260)) { it } + fadeIn(tween(260))
        },
        exitTransition = {
            slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(220))
        },
        popEnterTransition = {
            slideInHorizontally(tween(240)) { -it / 4 } + fadeIn(tween(240))
        },
        popExitTransition = {
            slideOutHorizontally(tween(220)) { it } + fadeOut(tween(220))
        }
    ) {
        composable(AppRoutes.MAIN) {
            MainScreen(
                onOpenWeb = { url, title ->
                    navController.navigate(AppRoutes.web(url, title))
                },
                onOpenUiList = { navController.navigate(AppRoutes.UI_LIST) },
                onOpenGlDemo = { navController.navigate(AppRoutes.GL_DEMO) },
                onFinish = onFinish
            )
        }
        composable(AppRoutes.UI_LIST) {
            UiListScreen(
                onBack = { navController.navigateUp() },
                onOpenGlOne = { title -> navController.navigate(AppRoutes.glOne(title)) }
            )
        }
        composable(AppRoutes.GL_DEMO) {
            GlDemoScreen(
                onBack = { navController.navigateUp() },
                onOpenGlOne = { title -> navController.navigate(AppRoutes.glOne(title)) },
                onOpenAirHockey = { title ->
                    navController.navigate(AppRoutes.airHockey(title))
                },
                onOpenBasicGraph = { title ->
                    navController.navigate(AppRoutes.basicGraph(title))
                }
            )
        }
        composable(AppRoutes.GL_ONE, arguments = titleArguments) { backStackEntry ->
            GlOneScreen(
                title = backStackEntry.arguments?.getString("title").orEmpty(),
                onBack = { navController.navigateUp() }
            )
        }
        composable(AppRoutes.AIR_HOCKEY, arguments = titleArguments) { backStackEntry ->
            AirHockeyScreen(
                title = backStackEntry.arguments?.getString("title").orEmpty(),
                onBack = { navController.navigateUp() }
            )
        }
        composable(AppRoutes.BASIC_GRAPH, arguments = titleArguments) { backStackEntry ->
            BasicGraphScreen(
                title = backStackEntry.arguments?.getString("title").orEmpty(),
                onBack = { navController.navigateUp() }
            )
        }
        composable(AppRoutes.WEB, arguments = webArguments) { backStackEntry ->
            WebScreen(
                url = backStackEntry.arguments?.getString("url").orEmpty(),
                title = backStackEntry.arguments?.getString("title").orEmpty(),
                onBack = { navController.navigateUp() }
            )
        }
    }
}
