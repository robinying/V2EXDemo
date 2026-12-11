package com.robin.v2exdemo.ui.compose.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SportsHockey
import androidx.compose.material.icons.rounded.TouchApp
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
    onOpenBasicGraph: (title: String) -> Unit,
    onOpenCube: (title: String) -> Unit,
    onOpenTexture: (title: String) -> Unit,
    onOpenVertexColor: (title: String) -> Unit,
    onOpenTouchDrag: (title: String) -> Unit,
    onOpenLighting: (title: String) -> Unit
) {
    val basic = stringResource(R.string.gl_demo_basic)
    val airHockey = stringResource(R.string.gl_demo_air_hockey)
    val basicGraph = stringResource(R.string.gl_demo_basic_graph)
    val cube = stringResource(R.string.gl_demo_cube)
    val texture = stringResource(R.string.gl_demo_texture)
    val vertexColor = stringResource(R.string.gl_demo_vertex_color)
    val touchDrag = stringResource(R.string.gl_demo_touch)
    val lighting = stringResource(R.string.gl_demo_lighting)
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
        ),
        DemoLink(
            title = cube,
            subtitle = stringResource(R.string.gl_demo_cube_desc),
            icon = Icons.Rounded.ViewInAr,
            onClick = { onOpenCube(cube) }
        ),
        DemoLink(
            title = texture,
            subtitle = stringResource(R.string.gl_demo_texture_desc),
            icon = Icons.Rounded.Image,
            onClick = { onOpenTexture(texture) }
        ),
        DemoLink(
            title = vertexColor,
            subtitle = stringResource(R.string.gl_demo_vertex_color_desc),
            icon = Icons.Rounded.Palette,
            onClick = { onOpenVertexColor(vertexColor) }
        ),
        DemoLink(
            title = touchDrag,
            subtitle = stringResource(R.string.gl_demo_touch_desc),
            icon = Icons.Rounded.TouchApp,
            onClick = { onOpenTouchDrag(touchDrag) }
        ),
        DemoLink(
            title = lighting,
            subtitle = stringResource(R.string.gl_demo_lighting_desc),
            icon = Icons.Rounded.LightMode,
            onClick = { onOpenLighting(lighting) }
        )
    )
    LinkListScreen(
        title = stringResource(R.string.title_gl_demo),
        links = links,
        onBack = onBack
    )
}
