package com.robin.v2exdemo.widget.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.robin.v2exdemo.R
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * 基础光照示例：立方体使用面法线与平行光计算 Lambert 漫反射。
 */
class LightingRender(private val context: Context) : GLSurfaceView.Renderer {

    companion object {
        private const val CUBE_HALF = 0.8f
        private const val CAMERA_Z = 6f
        private const val VERTICES_PER_FACE = 6
        private const val FACE_COUNT = 6
        private const val POSITION_COMPONENT_COUNT = 3
        private const val NORMAL_COMPONENT_COUNT = 3
        private const val FLOATS_PER_VERTEX = 6
        private const val STRIDE_BYTES = FLOATS_PER_VERTEX * 4
        private const val ROTATION_X_DEGREES_PER_SECOND = 25.0
        private const val ROTATION_Y_DEGREES_PER_SECOND = 40.0

        private const val A_POSITION = "a_Position"
        private const val A_NORMAL = "a_Normal"
        private const val U_COLOR = "u_Color"
        private const val U_MODEL_MATRIX = "u_ModelMatrix"
        private const val U_VIEW_MATRIX = "u_ViewMatrix"
        private const val U_PROJECTION_MATRIX = "u_ProjectionMatrix"
        private const val U_LIGHT_DIRECTION = "u_LightDirection"

        private val FACE_NORMALS = arrayOf(
            floatArrayOf(0f, 0f, 1f),
            floatArrayOf(0f, 0f, -1f),
            floatArrayOf(1f, 0f, 0f),
            floatArrayOf(-1f, 0f, 0f),
            floatArrayOf(0f, 1f, 0f),
            floatArrayOf(0f, -1f, 0f)
        )

        private val FACE_POSITIONS = arrayOf(
            floatArrayOf(
                -CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, CUBE_HALF
            ),
            floatArrayOf(
                CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF
            ),
            floatArrayOf(
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, CUBE_HALF, CUBE_HALF
            ),
            floatArrayOf(
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, -CUBE_HALF
            ),
            floatArrayOf(
                -CUBE_HALF, CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, CUBE_HALF,
                CUBE_HALF, CUBE_HALF, -CUBE_HALF,
                -CUBE_HALF, CUBE_HALF, -CUBE_HALF
            ),
            floatArrayOf(
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, -CUBE_HALF,
                CUBE_HALF, -CUBE_HALF, CUBE_HALF,
                -CUBE_HALF, -CUBE_HALF, CUBE_HALF
            )
        )

        private val CUBE_VERTICES: FloatArray = FloatArray(
            FACE_COUNT * VERTICES_PER_FACE * FLOATS_PER_VERTEX
        ).also { data ->
            var index = 0
            for (face in 0 until FACE_COUNT) {
                val positions = FACE_POSITIONS[face]
                val normal = FACE_NORMALS[face]
                for (vertex in 0 until VERTICES_PER_FACE) {
                    data[index++] = positions[vertex * POSITION_COMPONENT_COUNT]
                    data[index++] = positions[vertex * POSITION_COMPONENT_COUNT + 1]
                    data[index++] = positions[vertex * POSITION_COMPONENT_COUNT + 2]
                    data[index++] = normal[0]
                    data[index++] = normal[1]
                    data[index++] = normal[2]
                }
            }
        }

        private val CUBE_COLOR = floatArrayOf(0.55f, 0.78f, 0.95f, 1f)
        private val LIGHT_DIRECTION = floatArrayOf(0.4f, 0.8f, 0.6f)
    }

    private var program = 0
    private var aPositionLocation = 0
    private var aNormalLocation = 0
    private var uColorLocation = 0
    private var uModelMatrixLocation = 0
    private var uViewMatrixLocation = 0
    private var uProjectionMatrixLocation = 0
    private var uLightDirectionLocation = 0

    private val modelMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val vertexArray = VertexArray(CUBE_VERTICES)
    private val startedAtNanos = System.nanoTime()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        program = ShaderHelper.buildProgram(
            context,
            R.raw.lighting_vertex_shader,
            R.raw.lighting_fragment_shader
        )
        GLES20.glUseProgram(program)

        aPositionLocation = GLES20.glGetAttribLocation(program, A_POSITION)
        aNormalLocation = GLES20.glGetAttribLocation(program, A_NORMAL)
        uColorLocation = GLES20.glGetUniformLocation(program, U_COLOR)
        uModelMatrixLocation = GLES20.glGetUniformLocation(program, U_MODEL_MATRIX)
        uViewMatrixLocation = GLES20.glGetUniformLocation(program, U_VIEW_MATRIX)
        uProjectionMatrixLocation = GLES20.glGetUniformLocation(program, U_PROJECTION_MATRIX)
        uLightDirectionLocation = GLES20.glGetUniformLocation(program, U_LIGHT_DIRECTION)

        vertexArray.setVertexAttribPointer(
            0,
            aPositionLocation,
            POSITION_COMPONENT_COUNT,
            STRIDE_BYTES
        )
        vertexArray.setVertexAttribPointer(
            POSITION_COMPONENT_COUNT,
            aNormalLocation,
            NORMAL_COMPONENT_COUNT,
            STRIDE_BYTES
        )

        GLES20.glUniform4fv(uColorLocation, 1, CUBE_COLOR, 0)
        GLES20.glUniform3fv(uLightDirectionLocation, 1, LIGHT_DIRECTION, 0)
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
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, FACE_COUNT * VERTICES_PER_FACE)
    }
}
