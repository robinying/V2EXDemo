package com.robin.v2exdemo.widget.opengl

import android.opengl.Matrix

/**
 * 投影矩阵计算工具，避免各 Renderer 重复处理宽高比。
 */
object GlProjection {

    /** 2D 正交投影，纵向范围为 [-halfHeight, halfHeight]，横向按宽高比扩展。 */
    fun ortho(
        projectionMatrix: FloatArray,
        width: Int,
        height: Int,
        halfHeight: Float = 1.5f
    ) {
        val aspect = if (height == 0) 1f else width.toFloat() / height.toFloat()
        val halfWidth = halfHeight * aspect
        Matrix.orthoM(
            projectionMatrix,
            0,
            -halfWidth,
            halfWidth,
            -halfHeight,
            halfHeight,
            -1f,
            1f
        )
    }

    /** 3D 透视投影，默认 60° 纵向视场角。 */
    fun perspective(
        projectionMatrix: FloatArray,
        width: Int,
        height: Int,
        fovYDegrees: Float = 60f,
        near: Float = 0.1f,
        far: Float = 100f
    ) {
        val aspect = if (height == 0) 1f else width.toFloat() / height.toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, fovYDegrees, aspect, near, far)
    }
}
