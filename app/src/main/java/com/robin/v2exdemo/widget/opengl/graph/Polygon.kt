package com.robin.v2exdemo.widget.opengl.graph

import android.content.Context
import android.opengl.GLES20
import com.robin.v2exdemo.widget.opengl.Shape2D
import com.robin.v2exdemo.widget.opengl.VertexArray
import kotlin.math.cos
import kotlin.math.sin

/**
 * 多边形绘制：正六边形三角形扇。
 */
class Polygon(context: Context) : Shape2D(context) {

    companion object {
        private const val SIDE_COUNT = 6
        private const val RADIUS = 0.6f
    }

    init {
        val vertices = FloatArray((SIDE_COUNT + 2) * 2)
        for (index in 0..SIDE_COUNT) {
            val angle = 2.0 * Math.PI * index / SIDE_COUNT
            vertices[(index + 1) * 2] = (cos(angle) * RADIUS).toFloat()
            vertices[(index + 1) * 2 + 1] = (sin(angle) * RADIUS).toFloat()
        }
        vertexArray = VertexArray(vertices)
        POSITION_COMPONENT_COUNT = 2
        shapeColor = floatArrayOf(0.95f, 0.45f, 0.8f, 1f)
    }

    override fun draw() {
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, SIDE_COUNT + 2)
    }
}
