package com.robin.v2exdemo.widget.opengl.graph

import android.content.Context
import android.opengl.GLES20
import com.robin.v2exdemo.R
import com.robin.v2exdemo.widget.opengl.Shape2D
import com.robin.v2exdemo.widget.opengl.VertexArray
import kotlin.math.cos
import kotlin.math.sin

/**
 * 点绘制：圆形点阵。
 */
class Point(context: Context) : Shape2D(
    context,
    R.raw.point_vertex_shader,
    R.raw.point_fragment_shader
) {

    companion object {
        private const val POINT_COUNT = 12
        private const val RADIUS = 0.5f
    }

    init {
        val vertices = FloatArray(POINT_COUNT * 2)
        for (index in 0 until POINT_COUNT) {
            val angle = 2.0 * Math.PI * index / POINT_COUNT
            vertices[index * 2] = (cos(angle) * RADIUS).toFloat()
            vertices[index * 2 + 1] = (sin(angle) * RADIUS).toFloat()
        }
        vertexArray = VertexArray(vertices)
        POSITION_COMPONENT_COUNT = 2
        shapeColor = floatArrayOf(0.35f, 0.75f, 1f, 1f)
    }

    override fun draw() {
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, POINT_COUNT)
    }
}
