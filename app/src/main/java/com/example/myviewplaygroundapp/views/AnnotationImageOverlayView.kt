package com.example.myviewplaygroundapp.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import androidx.appcompat.widget.AppCompatImageView
import kotlin.math.abs

class AnnotationImageOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    private val paint: Paint = Paint()
    private val paths: MutableList<Path> = mutableListOf()
    private var currentPath: Path = Path()

    private var currentX: Float = 0F
    private var currentY: Float = 0F

    init {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        paint.color = Color.RED
        paint.strokeCap = Paint.Cap.ROUND
    }

    fun reset() {
        paths.clear()
        currentPath.reset()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paths.forEach {
            canvas.drawPath(it, paint)
        }
    }
    // TODO add change color pallte
    // TODO optimize the whole image & take photo flow
    // TODO save the edited image into gallery

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        event?.let { safeEvent ->
            val x = safeEvent.x
            val y = safeEvent.y
            return when (safeEvent.action) {
                MotionEvent.ACTION_DOWN -> {
                    handleTouchDown(x, y)
                    invalidate()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    handleTouchMove(x, y)
                    invalidate()
                    true
                }
                MotionEvent.ACTION_UP -> {
                    handleTouchUp(x, y)
                    invalidate()
                    true
                }
                else -> false
            }
        } ?: return false
    }

    private fun handleTouchDown(x: Float, y: Float) {
//        currentPath.reset()
        currentPath = Path()
        paths.add(currentPath)
        currentPath.moveTo(x, y)
        currentX = x
        currentY = y
    }

    private fun handleTouchMove(x: Float, y: Float) {
        val dx = abs(x- currentX)
        val dy = abs(y- currentY)
        if (dx  >= TOUCH_TOLERANCE || dy >= TOUCH_TOLERANCE) {
            // TODO understand this
            currentPath.quadTo(currentX, currentY, (currentX + x) / 2, (currentY + y) / 2)
            currentX = x
            currentY = y
        }
    }

    private fun handleTouchUp(x: Float, y: Float) {
        currentPath.lineTo(x, y)
    }

    companion object {
        const val TOUCH_TOLERANCE = 4f
    }

}