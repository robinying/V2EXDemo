package com.robin.v2exdemo.widget.opengl.graph

import android.content.Context
import android.opengl.GLES20
import com.robin.v2exdemo.widget.opengl.Shape2D
import com.robin.v2exdemo.widget.opengl.VertexArray

/**
 * 线段绘制：交叉线与水平线。
 */
class Line(context: Context) : Shape2D(context) {

    companion object {
        private const val VERTEX_COUNT = 6
        private const val MAX_X = 0.6f
        private const val MAX_Y = 0.45f
    }

    init {
        val vertices = floatArrayOf(
            -MAX_X, -MAX_Y, MAX_X, MAX_Y,
            -MAX_X, MAX_Y, MAX_X, -MAX_Y,
            -MAX_X, 0f, MAX_X, 0f
        )
        vertexArray = VertexArray(vertices)
        POSITION_COMPONENT_COUNT = 2
        lineWidth = 4f
        shapeColor = floatArrayOf(1f, 0.78f, 0.25f, 1f)
    }

    override fun draw() {
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, VERTEX_COUNT)
    }
}
