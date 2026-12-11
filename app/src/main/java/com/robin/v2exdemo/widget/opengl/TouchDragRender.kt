package com.robin.v2exdemo.widget.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.robin.v2exdemo.R
import kotlin.math.cos
import kotlin.math.sin
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * 触摸拖拽示例：把屏幕坐标映射到正交世界坐标，拖动圆形。
 */
class TouchDragRender(private val context: Context) : GLSurfaceView.Renderer {

    companion object {
        private const val SEGMENT_COUNT = 48
        private const val RADIUS = 0.18f
        private const val RING_SCALE = 1.12f
        private const val VIEW_HALF_HEIGHT = 1.5f
        private const val POSITION_COMPONENT_COUNT = 2

        private const val A_POSITION = "a_Position"
        private const val U_COLOR = "u_Color"
        private const val U_MODEL_MATRIX = "u_ModelMatrix"
        private const val U_VIEW_MATRIX = "u_ViewMatrix"
        private const val U_PROJECTION_MATRIX = "u_ProjectionMatrix"

        private val FILL_COLOR = floatArrayOf(0.30f, 0.65f, 0.95f, 1f)
        private val RING_COLOR = floatArrayOf(0.95f, 0.97f, 1f, 1f)

        private val CIRCLE_VERTICES: FloatArray = FloatArray((SEGMENT_COUNT + 2) * 2)
            .also { data ->
                for (index in 0..SEGMENT_COUNT) {
                    val angle = 2.0 * Math.PI * index / SEGMENT_COUNT
                    data[(index + 1) * 2] = (cos(angle) * RADIUS).toFloat()
                    data[(index + 1) * 2 + 1] = (sin(angle) * RADIUS).toFloat()
                }
            }
    }

    private var program = 0
    private var aPositionLocation = 0
    private var uColorLocation = 0
    private var uModelMatrixLocation = 0
    private var uViewMatrixLocation = 0
    private var uProjectionMatrixLocation = 0

    private val modelMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val vertexArray = VertexArray(CIRCLE_VERTICES)

    @Volatile
    private var centerX = 0f

    @Volatile
    private var centerY = 0f

    private var surfaceWidth = 0
    private var surfaceHeight = 0

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        program = ShaderHelper.buildProgram(
            context,
            R.raw.line_vertex_shader,
            R.raw.line_fragment_shader
        )
        GLES20.glUseProgram(program)

        aPositionLocation = GLES20.glGetAttribLocation(program, A_POSITION)
        uColorLocation = GLES20.glGetUniformLocation(program, U_COLOR)
        uModelMatrixLocation = GLES20.glGetUniformLocation(program, U_MODEL_MATRIX)
        uViewMatrixLocation = GLES20.glGetUniformLocation(program, U_VIEW_MATRIX)
        uProjectionMatrixLocation = GLES20.glGetUniformLocation(program, U_PROJECTION_MATRIX)

        vertexArray.setVertexAttribPointer(
            0,
            aPositionLocation,
            POSITION_COMPONENT_COUNT,
            0
        )
        Matrix.setIdentityM(viewMatrix, 0)
        GLES20.glLineWidth(3f)
        GLES20.glClearColor(0.05f, 0.07f, 0.10f, 1f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        surfaceWidth = width
        surfaceHeight = height
        GLES20.glViewport(0, 0, width, height)
        GlProjection.ortho(projectionMatrix, width, height, VIEW_HALF_HEIGHT)
    }

    /**
     * 接收触摸事件并把屏幕坐标转换为世界坐标。
     * @param x 相对于 GLSurfaceView 的 x 坐标
     * @param y 相对于 GLSurfaceView 的 y 坐标
     */
    fun onTouch(x: Float, y: Float) {
        if (surfaceWidth == 0 || surfaceHeight == 0) {
            return
        }
        val aspect = surfaceWidth.toFloat() / surfaceHeight.toFloat()
        val halfWidth = VIEW_HALF_HEIGHT * aspect
        val worldX = (x / surfaceWidth * 2f - 1f) * halfWidth
        val worldY = -(y / surfaceHeight * 2f - 1f) * VIEW_HALF_HEIGHT
        centerX = worldX.coerceIn(-halfWidth + RADIUS, halfWidth - RADIUS)
        centerY = worldY.coerceIn(-VIEW_HALF_HEIGHT + RADIUS, VIEW_HALF_HEIGHT - RADIUS)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, centerX, centerY, 0f)

        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(uModelMatrixLocation, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uViewMatrixLocation, 1, false, viewMatrix, 0)
        GLES20.glUniformMatrix4fv(uProjectionMatrixLocation, 1, false, projectionMatrix, 0)

        GLES20.glUniform4fv(uColorLocation, 1, FILL_COLOR, 0)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, SEGMENT_COUNT + 2)

        // 外圈稍微放大，避免与填充圆边缘重合
        Matrix.scaleM(modelMatrix, 0, RING_SCALE, RING_SCALE, 1f)
        GLES20.glUniformMatrix4fv(uModelMatrixLocation, 1, false, modelMatrix, 0)
        GLES20.glUniform4fv(uColorLocation, 1, RING_COLOR, 0)
        GLES20.glDrawArrays(GLES20.GL_LINE_LOOP, 1, SEGMENT_COUNT)
    }
}
