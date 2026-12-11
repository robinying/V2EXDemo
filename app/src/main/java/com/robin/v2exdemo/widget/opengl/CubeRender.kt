package com.robin.v2exdemo.widget.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.robin.v2exdemo.R
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * 旋转立方体示例：透视投影 + 深度测试，六个面使用不同颜色。
 */
class CubeRender(private val context: Context) : GLSurfaceView.Renderer {

    companion object {
        private const val CUBE_HALF = 0.8f
        private const val CAMERA_Z = 6f
        private const val VERTICES_PER_FACE = 6
        private const val FACE_COUNT = 6
        private const val POSITION_COMPONENT_COUNT = 3
        private const val ROTATION_X_DEGREES_PER_SECOND = 35.0
        private const val ROTATION_Y_DEGREES_PER_SECOND = 50.0

        private const val A_POSITION = "a_Position"
        private const val U_COLOR = "u_Color"
        private const val U_MODEL_MATRIX = "u_ModelMatrix"
        private const val U_VIEW_MATRIX = "u_ViewMatrix"
        private const val U_PROJECTION_MATRIX = "u_ProjectionMatrix"

        private val FACE_POSITIONS = arrayOf(
            // 前面 +Z
            floatArrayOf(
                -CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, CUBE_HALF
            ),
            // 后面 -Z
            floatArrayOf(
                CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF
            ),
            // 右面 +X
            floatArrayOf(
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, CUBE_HALF, CUBE_HALF
            ),
            // 左面 -X
            floatArrayOf(
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, -CUBE_HALF
            ),
            // 上面 +Y
            floatArrayOf(
                -CUBE_HALF, CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, -CUBE_HALF
            ),
            // 下面 -Y
            floatArrayOf(
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, CUBE_HALF
            )
        )

        private val FACE_COLORS = arrayOf(
            floatArrayOf(0.95f, 0.35f, 0.35f, 1f),
            floatArrayOf(0.95f, 0.60f, 0.25f, 1f),
            floatArrayOf(0.95f, 0.85f, 0.30f, 1f),
            floatArrayOf(0.40f, 0.80f, 0.45f, 1f),
            floatArrayOf(0.30f, 0.65f, 0.95f, 1f),
            floatArrayOf(0.65f, 0.45f, 0.95f, 1f)
        )

        private val CUBE_VERTICES: FloatArray = FloatArray(
            FACE_COUNT * VERTICES_PER_FACE * POSITION_COMPONENT_COUNT
        ).also { data ->
            var index = 0
            FACE_POSITIONS.forEach { face ->
                face.forEach { value ->
                    data[index++] = value
                }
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
    private val vertexArray = VertexArray(CUBE_VERTICES)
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
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glClearColor(0.05f, 0.07f, 0.10f, 1f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        GlProjection.perspective(projectionMatrix, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val elapsedSeconds = (System.nanoTime() - startedAtNanos) / 1_000_000_000.0
        val rotationX = (elapsedSeconds * ROTATION_X_DEGREES_PER_SECOND % 360.0).toFloat()
        val rotationY = (elapsedSeconds * ROTATION_Y_DEGREES_PER_SECOND % 360.0).toFloat()

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, rotationX, 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, rotationY, 0f, 1f, 0f)

        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(uModelMatrixLocation, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uViewMatrixLocation, 1, false, viewMatrix, 0)
        GLES20.glUniformMatrix4fv(uProjectionMatrixLocation, 1, false, projectionMatrix, 0)

        for (face in 0 until FACE_COUNT) {
            GLES20.glUniform4fv(uColorLocation, 1, FACE_COLORS[face], 0)
            GLES20.glDrawArrays(
                GLES20.GL_TRIANGLES,
                face * VERTICES_PER_FACE,
                VERTICES_PER_FACE
            )
        }
    }
}
