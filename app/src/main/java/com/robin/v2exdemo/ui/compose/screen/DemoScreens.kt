package com.robin.v2exdemo.ui.compose.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.SportsHockey
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.robin.v2exdemo.R

/** 自定义界面列表页。 */
@Composable
fun UiListScreen(
    onBack: () -> Unit,
    onOpenGlOne: (title: String) -> Unit
) {
    val demoOne = stringResource(R.string.ui_demo_one)
    val demoTwo = stringResource(R.string.ui_demo_two)
    val links = listOf(
        DemoLink(
            title = demoOne,
            subtitle = stringResource(R.string.ui_demo_one_desc),
            icon = Icons.Rounded.Widgets,
            onClick = { onOpenGlOne(demoOne) }
        ),
        DemoLink(
            title = demoTwo,
            subtitle = stringResource(R.string.ui_demo_two_desc),
            icon = Icons.Rounded.Tune,
            onClick = { onOpenGlOne(demoTwo) }
        )
    )
    LinkListScreen(
        title = stringResource(R.string.title_custom_view),
        links = links,
        onBack = onBack
    )
}

/** OpenGL 演示列表页。 */
@Composable
fun GlDemoScreen(
    onBack: () -> Unit,
    onOpenGlOne: (title: String) -> Unit,
    onOpenAirHockey: (title: String) -> Unit,
    onOpenBasicGraph: (title: String) -> Unit
) {
    val basic = stringResource(R.string.gl_demo_basic)
    val airHockey = stringResource(R.string.gl_demo_air_hockey)
    val basicGraph = stringResource(R.string.gl_demo_basic_graph)
    val links = listOf(
        DemoLink(
            title = basic,
            subtitle = stringResource(R.string.gl_demo_basic_desc),
            icon = Icons.Rounded.ViewInAr,
            onClick = { onOpenGlOne(basic) }
        ),
        DemoLink(
            title = airHockey,
            subtitle = stringResource(R.string.gl_demo_air_hockey_desc),
            icon = Icons.Rounded.SportsHockey,
            onClick = { onOpenAirHockey(airHockey) }
        ),
        DemoLink(
            title = basicGraph,
            subtitle = stringResource(R.string.gl_demo_basic_graph_desc),
            icon = Icons.Rounded.Category,
            onClick = { onOpenBasicGraph(basicGraph) }
        )
    )
    LinkListScreen(
        title = stringResource(R.string.title_gl_demo),
        links = links,
        onBack = onBack
    )
}
