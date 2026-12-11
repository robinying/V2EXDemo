package com.robin.v2exdemo.ui.compose.screen

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.robin.v2exdemo.R
import com.robin.v2exdemo.app.util.OpenGlUtil
import com.robin.v2exdemo.ui.compose.component.LocalSnackbarHostState
import com.robin.v2exdemo.ui.compose.component.MessageState
import com.robin.v2exdemo.widget.opengl.AirHockeyRender
import com.robin.v2exdemo.widget.opengl.BaseShape
import com.robin.v2exdemo.widget.opengl.BasicShapeRender
import com.robin.v2exdemo.widget.opengl.CubeRender
import com.robin.v2exdemo.widget.opengl.GLOneRender
import com.robin.v2exdemo.widget.opengl.LightingRender
import com.robin.v2exdemo.widget.opengl.TextureRender
import com.robin.v2exdemo.widget.opengl.TouchDragRender
import com.robin.v2exdemo.widget.opengl.VertexColorRender
import com.robin.v2exdemo.widget.opengl.graph.Circle
import com.robin.v2exdemo.widget.opengl.graph.Line
import com.robin.v2exdemo.widget.opengl.graph.Point
import com.robin.v2exdemo.widget.opengl.graph.Polygon
import com.robin.v2exdemo.widget.opengl.graph.Rectangle

/** 持有 GLSurfaceView 引用，供生命周期与菜单操作使用。 */
internal class GlViewHolder {
    var view: GLSurfaceView? = null
}

/**
 * OpenGL 页面骨架：Compose 负责工具栏与页面切换，GLSurfaceView 通过 AndroidView 承载。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlSurfaceScreen(
    title: String,
    onBack: () -> Unit,
    renderMode: Int,
    rendererFactory: (Context) -> GLSurfaceView.Renderer,
    useDepthBuffer: Boolean = false,
    onViewCreated: (GLSurfaceView) -> Unit = {},
    topBarActions: @Composable RowScope.() -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val holder = remember { GlViewHolder() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> holder.view?.onResume()
                Lifecycle.Event.ON_PAUSE -> holder.view?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            holder.view?.onPause()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = topBarActions
            )
        },
        snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!OpenGlUtil.supportsEs2(context)) {
                MessageState(
                    title = stringResource(R.string.gl_not_supported),
                    message = stringResource(R.string.gl_not_supported_desc),
                    icon = Icons.Rounded.ErrorOutline,
                    onAction = onBack
                )
            } else {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    factory = { viewContext ->
                        GLSurfaceView(viewContext).apply {
                            if (useDepthBuffer) {
                                // 3D 场景需要深度缓冲，保证面片遮挡关系正确
                                setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                            }
                            setEGLContextClientVersion(2)
                            setRenderer(rendererFactory(viewContext))
                            this.renderMode = renderMode
                            holder.view = this
                            onViewCreated(this)
                            onResume()
                        }
                    },
                    onRelease = { view ->
                        view.onPause()
                        if (holder.view === view) {
                            holder.view = null
                        }
                    }
                )
            }
            overlay()
        }
    }
}

/** OpenGL 基础示例。 */
@Composable
fun GlOneScreen(title: String, onBack: () -> Unit) {
    GlSurfaceScreen(
        title = title,
        onBack = onBack,
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY,
        rendererFactory = { context -> GLOneRender(context) }
    )
}

/** 空气曲棍球示例。 */
@Composable
fun AirHockeyScreen(title: String, onBack: () -> Unit) {
    GlSurfaceScreen(
        title = title,
        onBack = onBack,
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY,
        rendererFactory = { context -> AirHockeyRender(context) }
    )
}

private data class GraphShape(
    val titleRes: Int,
    val clazz: Class<out BaseShape>
)

/** 基本图形示例，顶部菜单切换绘制的图形。 */
@Composable
fun BasicGraphScreen(title: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val renderer = remember(context) {
        BasicShapeRender(context).apply { setShape(Line::class.java) }
    }
    val holder = remember { GlViewHolder() }
    var menuExpanded by remember { mutableStateOf(false) }
    var selectedShape by remember {
        mutableStateOf<Class<out BaseShape>>(Line::class.java)
    }
    val shapes = remember {
        listOf(
            GraphShape(R.string.graph_point, Point::class.java),
            GraphShape(R.string.graph_line, Line::class.java),
            GraphShape(R.string.graph_circle, Circle::class.java),
            GraphShape(R.string.graph_rectangle, Rectangle::class.java),
            GraphShape(R.string.graph_polygon, Polygon::class.java)
        )
    }

    GlSurfaceScreen(
        title = title,
        onBack = onBack,
        renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY,
        rendererFactory = { renderer },
        onViewCreated = { view -> holder.view = view },
        topBarActions = {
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
                shapes.forEach { shape ->
                    DropdownMenuItem(
                        text = { Text(stringResource(shape.titleRes)) },
                        trailingIcon = {
                            if (selectedShape == shape.clazz) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null
                                )
                            }
                        },
                        onClick = {
                            menuExpanded = false
                            selectedShape = shape.clazz
                            renderer.setShape(shape.clazz)
                            holder.view?.requestRender()
                        }
                    )
                }
            }
        }
    )
}


/** 旋转立方体：3D 透视 + 深度测试。 */
@Composable
fun CubeScreen(title: String, onBack: () -> Unit) {
    GlSurfaceScreen(
        title = title,
        onBack = onBack,
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY,
        rendererFactory = { context -> CubeRender(context) },
        useDepthBuffer = true
    )
}

/** 纹理贴图：UV 坐标与纹理采样。 */
@Composable
fun TextureScreen(title: String, onBack: () -> Unit) {
    GlSurfaceScreen(
        title = title,
        onBack = onBack,
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY,
        rendererFactory = { context -> TextureRender(context) }
    )
}

/** 顶点颜色渐变。 */
@Composable
fun VertexColorScreen(title: String, onBack: () -> Unit) {
    GlSurfaceScreen(
        title = title,
        onBack = onBack,
        renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY,
        rendererFactory = { context -> VertexColorRender(context) }
    )
}

/** 触摸拖拽：屏幕坐标映射到世界坐标。 */
@Composable
fun TouchDragScreen(title: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val renderer = remember(context) { TouchDragRender(context) }
    GlSurfaceScreen(
        title = title,
        onBack = onBack,
        renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY,
        rendererFactory = { renderer },
        onViewCreated = { view ->
            view.setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                        renderer.onTouch(event.x, event.y)
                        view.requestRender()
                        true
                    }

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> true
                    else -> false
                }
            }
            view.requestRender()
        },
        overlay = {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp, start = 24.dp, end = 24.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                tonalElevation = 2.dp
            ) {
                Text(
                    text = stringResource(R.string.gl_touch_hint),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
}

/** 基础光照：法线 + 平行光漫反射。 */
@Composable
fun LightingScreen(title: String, onBack: () -> Unit) {
    GlSurfaceScreen(
        title = title,
        onBack = onBack,
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY,
        rendererFactory = { context -> LightingRender(context) },
        useDepthBuffer = true
    )
}
