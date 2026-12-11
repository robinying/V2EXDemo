package com.robin.v2exdemo.widget.opengl

import android.content.Context
import com.robin.v2exdemo.widget.opengl.graph.Point

import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class BasicShapeRender(context: Context) : BaseRenderer(context) {

    lateinit var shape: BaseShape

    @Volatile
    var clazz: Class<out BaseShape> = Point::class.java
        private set

    @Volatile
    private var pendingShape: Class<out BaseShape>? = null

    private var surfaceWidth = 0
    private var surfaceHeight = 0

    /**
     * 切换图形。实际重建推迟到 GL 线程的 onDrawFrame，确保在有效 GL 上下文中创建资源。
     */
    fun setShape(shape: Class<out BaseShape>) {
        if (clazz == shape) {
            return
        }
        clazz = shape
        pendingShape = shape
    }

    override fun onSurfaceCreated(gl: GL10, config: EGLConfig) {
        super.onSurfaceCreated(gl, config)
        shape = createShape(clazz)
        shape.onSurfaceCreated(gl, config)
        if (surfaceWidth > 0 && surfaceHeight > 0) {
            shape.onSurfaceChanged(gl, surfaceWidth, surfaceHeight)
        }
    }

    override fun onSurfaceChanged(gl: GL10, width: Int, height: Int) {
        surfaceWidth = width
        surfaceHeight = height
        shape.onSurfaceChanged(gl, width, height)
    }

    override fun onDrawFrame(gl: GL10) {
        pendingShape?.let { newClass ->
            pendingShape = null
            shape.onSurfaceDestroyed()
            shape = createShape(newClass)
            shape.onSurfaceCreated(gl, null)
            if (surfaceWidth > 0 && surfaceHeight > 0) {
                shape.onSurfaceChanged(gl, surfaceWidth, surfaceHeight)
            }
        }
        shape.onDrawFrame(gl)
    }

    override fun onSurfaceDestroyed() {
        shape.onSurfaceDestroyed()
    }

    private fun createShape(target: Class<out BaseShape>): BaseShape {
        return try {
            val constructor = target.getDeclaredConstructor(Context::class.java)
            constructor.isAccessible = true
            constructor.newInstance(mContext)
        } catch (e: Exception) {
            Point(mContext)
        }
    }
}
