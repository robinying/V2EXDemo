package com.robin.v2exdemo.widget.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.Matrix
import androidx.annotation.RawRes
import com.robin.v2exdemo.R
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * 2D 图形基类：统一使用正交投影与 MVP 矩阵。
 * 子类只需准备顶点数据、颜色并实现 [draw]。
 */
abstract class Shape2D(
    context: Context,
    @RawRes vertexShaderRes: Int = R.raw.line_vertex_shader,
    @RawRes fragmentShaderRes: Int = R.raw.line_fragment_shader
) : BaseShape(context) {

    protected var aPositionLocation = 0
    private var uColorLocation = 0
    private var uModelMatrixLocation = 0
    private var uViewMatrixLocation = 0
    private var uProjectionMatrixLocation = 0

    protected var shapeColor = floatArrayOf(1f, 1f, 1f, 1f)
    protected var lineWidth = 0f

    init {
        mProgram = ShaderHelper.buildProgram(context, vertexShaderRes, fragmentShaderRes)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glUseProgram(mProgram)
        aPositionLocation = GLES20.glGetAttribLocation(mProgram, A_POSITION)
        uColorLocation = GLES20.glGetUniformLocation(mProgram, U_COLOR)
        uModelMatrixLocation = GLES20.glGetUniformLocation(mProgram, U_MODEL_MATRIX)
        uViewMatrixLocation = GLES20.glGetUniformLocation(mProgram, U_VIEW_MATRIX)
        uProjectionMatrixLocation = GLES20.glGetUniformLocation(mProgram, U_PROJECTION_MATRIX)

        // 顶点数据在子类构造时准备，这里绑定到当前 program
        vertexArray?.setVertexAttribPointer(0, aPositionLocation, POSITION_COMPONENT_COUNT, 0)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.setIdentityM(viewMatrix, 0)
        Matrix.setIdentityM(projectionMatrix, 0)
        GLES20.glClearColor(BACKGROUND_RED, BACKGROUND_GREEN, BACKGROUND_BLUE, 1f)
        if (lineWidth > 0f) {
            GLES20.glLineWidth(lineWidth)
        }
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
        GLES20.glUseProgram(mProgram)
        GLES20.glUniform4fv(uColorLocation, 1, shapeColor, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLocation, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uViewMatrixLocation, 1, false, viewMatrix, 0)
        GLES20.glUniformMatrix4fv(uProjectionMatrixLocation, 1, false, projectionMatrix, 0)
        draw()
    }

    /** 子类执行实际的 glDrawArrays 调用。 */
    protected abstract fun draw()

    override fun onSurfaceDestroyed() {
        super.onSurfaceDestroyed()
        if (mProgram != 0) {
            GLES20.glDeleteProgram(mProgram)
            mProgram = 0
        }
    }

    protected companion object {
        /** 正交投影的纵向半高，横向按屏幕宽高比扩展。 */
        const val VIEW_HALF_HEIGHT = 1.5f

        private const val BACKGROUND_RED = 0.05f
        private const val BACKGROUND_GREEN = 0.07f
        private const val BACKGROUND_BLUE = 0.10f

        const val U_COLOR = "u_Color"
        const val A_POSITION = "a_Position"
        const val U_MODEL_MATRIX = "u_ModelMatrix"
        const val U_VIEW_MATRIX = "u_ViewMatrix"
        const val U_PROJECTION_MATRIX = "u_ProjectionMatrix"
    }
}
