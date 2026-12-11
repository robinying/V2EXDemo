package com.robin.v2exdemo.widget.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.robin.v2exdemo.R
import kotlin.math.sin
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * 纹理贴图示例：使用 UV 坐标把品牌纹理贴到矩形上，并做周期性翻转。
 */
class TextureRender(private val context: Context) : GLSurfaceView.Renderer {

    companion object {
        private const val QUAD_HALF = 0.9f
        private const val CAMERA_Z = 4.5f
        private const val POSITION_COMPONENT_COUNT = 2
        private const val TEXTURE_COMPONENT_COUNT = 2
        private const val FLOATS_PER_VERTEX = 4
        private const val STRIDE_BYTES = FLOATS_PER_VERTEX * 4
        private const val ROTATION_AMPLITUDE_DEGREES = 35f
        private const val ROTATION_SPEED = 0.9

        private const val A_POSITION = "a_Position"
        private const val A_TEXTURE_COORDINATES = "a_TextureCoordinates"
        private const val U_TEXTURE_UNIT = "u_TextureUnit"
        private const val U_MODEL_MATRIX = "u_ModelMatrix"
        private const val U_VIEW_MATRIX = "u_ViewMatrix"
        private const val U_PROJECTION_MATRIX = "u_ProjectionMatrix"

        private val QUAD_VERTICES = floatArrayOf(
            // x, y, u, v  —— v 轴翻转以匹配位图原点
            -QUAD_HALF, -QUAD_HALF, 0f, 1f,
            QUAD_HALF, -QUAD_HALF, 1f, 1f,
            -QUAD_HALF, QUAD_HALF, 0f, 0f,
            QUAD_HALF, QUAD_HALF, 1f, 0f
        )
    }

    private var program = 0
    private var aPositionLocation = 0
    private var aTextureCoordinatesLocation = 0
    private var uTextureUnitLocation = 0
    private var uModelMatrixLocation = 0
    private var uViewMatrixLocation = 0
    private var uProjectionMatrixLocation = 0
    private var textureId = 0

    private val modelMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val vertexArray = VertexArray(QUAD_VERTICES)
    private val startedAtNanos = System.nanoTime()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        program = ShaderHelper.buildProgram(
            context,
            R.raw.texture_vertex_shader,
            R.raw.texture_fragment_shader
        )
        GLES20.glUseProgram(program)

        aPositionLocation = GLES20.glGetAttribLocation(program, A_POSITION)
        aTextureCoordinatesLocation =
            GLES20.glGetAttribLocation(program, A_TEXTURE_COORDINATES)
        uTextureUnitLocation = GLES20.glGetUniformLocation(program, U_TEXTURE_UNIT)
        uModelMatrixLocation = GLES20.glGetUniformLocation(program, U_MODEL_MATRIX)
        uViewMatrixLocation = GLES20.glGetUniformLocation(program, U_VIEW_MATRIX)
        uProjectionMatrixLocation = GLES20.glGetUniformLocation(program, U_PROJECTION_MATRIX)

        vertexArray.setVertexAttribPointer(
            0,
            aPositionLocation,
            POSITION_COMPONENT_COUNT,
            STRIDE_BYTES
        )
        vertexArray.setVertexAttribPointer(
            POSITION_COMPONENT_COUNT,
            aTextureCoordinatesLocation,
            TEXTURE_COMPONENT_COUNT,
            STRIDE_BYTES
        )

        textureId = TextureHelper.loadTexture(context, R.drawable.gl_texture_demo)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(uTextureUnitLocation, 0)

        Matrix.setLookAtM(
            viewMatrix,
            0,
            0f,
            0f,
            CAMERA_Z,
            0f,
            0f,
            0f,
            0f,
            1f,
            0f
        )
        GLES20.glClearColor(0.05f, 0.07f, 0.10f, 1f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        GlProjection.perspective(projectionMatrix, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        val elapsedSeconds = (System.nanoTime() - startedAtNanos) / 1_000_000_000.0
        val rotationY = (sin(elapsedSeconds * ROTATION_SPEED) * ROTATION_AMPLITUDE_DEGREES)
            .toFloat()

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, 12f, 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, rotationY, 0f, 1f, 0f)

        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(uModelMatrixLocation, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uViewMatrixLocation, 1, false, viewMatrix, 0)
        GLES20.glUniformMatrix4fv(uProjectionMatrixLocation, 1, false, projectionMatrix, 0)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
    }
}
