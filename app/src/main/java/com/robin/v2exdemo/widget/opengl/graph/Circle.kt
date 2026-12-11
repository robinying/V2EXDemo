package com.robin.v2exdemo.widget.opengl.graph

import android.content.Context
import android.opengl.GLES20
import com.robin.v2exdemo.widget.opengl.Shape2D
import com.robin.v2exdemo.widget.opengl.VertexArray
import kotlin.math.cos
import kotlin.math.sin

/**
 * 圆形绘制：三角形扇。
 */
class Circle(context: Context) : Shape2D(context) {

    companion object {
        private const val SEGMENT_COUNT = 64
        private const val RADIUS = 0.55f
    }

    init {
        // 圆心 + 环上各点，最后一个点与第一个点重合以闭合三角形扇
        val vertices = FloatArray((SEGMENT_COUNT + 2) * 2)
        for (index in 0..SEGMENT_COUNT) {
            val angle = 2.0 * Math.PI * index / SEGMENT_COUNT
            vertices[(index + 1) * 2] = (cos(angle) * RADIUS).toFloat()
            vertices[(index + 1) * 2 + 1] = (sin(angle) * RADIUS).toFloat()
        }
        vertexArray = VertexArray(vertices)
        POSITION_COMPONENT_COUNT = 2
        shapeColor = floatArrayOf(0.35f, 0.9f, 0.6f, 1f)
    }

    override fun draw() {
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, SEGMENT_COUNT + 2)
    }
}
