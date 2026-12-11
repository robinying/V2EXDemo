package com.robin.v2exdemo.widget.opengl

import android.content.Context
import android.graphics.Color
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.robin.v2exdemo.R
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * OpenGL 基本使用示例：绘制一个持续旋转、颜色渐变的三角形。
 */
class GLOneRender(private val context: Context) : GLSurfaceView.Renderer {

    companion object {
        private const val POSITION_COMPONENT_COUNT = 2
        private const val VIEW_HALF_HEIGHT = 1.5f
        private const val ROTATION_DEGREES_PER_SECOND = 60.0
        private const val HUE_DEGREES_PER_SECOND = 40.0

        private const val A_POSITION = "a_Position"
        private const val U_COLOR = "u_Color"
        private const val U_MODEL_MATRIX = "u_ModelMatrix"
        private const val U_VIEW_MATRIX = "u_ViewMatrix"
        private const val U_PROJECTION_MATRIX = "u_ProjectionMatrix"

        private val TRIANGLE_VERTICES = floatArrayOf(
            0f, 0.6f,
            -0.55f, -0.5f,
            0.55f, -0.5f
        )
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
    private val vertexArray = VertexArray(TRIANGLE_VERTICES)
    private val startedAtNanos = System.nanoTime()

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
        GLES20.glClearColor(0.05f, 0.07f, 0.10f, 1f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = if (height == 0) 1f else width.toFloat() / height.toFloat()
        val halfWidth = VIEW_HALF_HEIGHT * aspect
        Matrix.orthoM(
            projectionMatrix,
            0,
            -halfWidth,
            halfWidth,
            -VIEW_HALF_HEIGHT,
            VIEW_HALF_HEIGHT,
            -1f,
            1f
        )
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        val elapsedSeconds = (System.nanoTime() - startedAtNanos) / 1_000_000_000.0
        val rotation = (elapsedSeconds * ROTATION_DEGREES_PER_SECOND % 360.0).toFloat()
        val hue = (elapsedSeconds * HUE_DEGREES_PER_SECOND % 360.0).toFloat()
        val color = Color.HSVToColor(floatArrayOf(hue, 0.55f, 1f))

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, rotation, 0f, 0f, 1f)

        GLES20.glUseProgram(program)
        GLES20.glUniform4f(
            uColorLocation,
            Color.red(color) / 255f,
            Color.green(color) / 255f,
            Color.blue(color) / 255f,
            1f
        )
        GLES20.glUniformMatrix4fv(uModelMatrixLocation, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uViewMatrixLocation, 1, false, viewMatrix, 0)
        GLES20.glUniformMatrix4fv(uProjectionMatrixLocation, 1, false, projectionMatrix, 0)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 3)
    }
}
