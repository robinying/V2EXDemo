package com.robin.v2exdemo.widget.opengl.graph

import android.content.Context
import android.opengl.GLES20
import com.robin.v2exdemo.widget.opengl.Shape2D
import com.robin.v2exdemo.widget.opengl.VertexArray

/**
 * 矩形绘制：两个三角形组成填充矩形。
 */
class Rectangle(context: Context) : Shape2D(context) {

    companion object {
        private const val HALF_WIDTH = 0.55f
        private const val HALF_HEIGHT = 0.4f
        private const val VERTEX_COUNT = 6
    }

    init {
        val vertices = floatArrayOf(
            -HALF_WIDTH, -HALF_HEIGHT, HALF_WIDTH, -HALF_HEIGHT, -HALF_WIDTH, HALF_HEIGHT,
            -HALF_WIDTH, HALF_HEIGHT, HALF_WIDTH, -HALF_HEIGHT, HALF_WIDTH, HALF_HEIGHT
        )
        vertexArray = VertexArray(vertices)
        POSITION_COMPONENT_COUNT = 2
        shapeColor = floatArrayOf(1f, 0.55f, 0.25f, 1f)
    }

    override fun draw() {
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, VERTEX_COUNT)
    }
}
