package com.raw.camera.ui.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.AttributeSet
import android.view.View

/**
 * Draws cinematic aspect ratio guides (e.g. 2.39:1, 1.85:1).
 */
class AspectRatioOverlay @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint().apply {
        color = Color.BLACK
        style = Paint.Style.FILL
        alpha = 200 // Semi-transparent black bars
    }
    
    private var ratio: Float = 0f // 0 = Off

    fun setAspectRatio(newRatio: Float) {
        ratio = newRatio
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (ratio <= 0) return

        val w = width.toFloat()
        val h = height.toFloat()
        val screenRatio = w / h
        
        if (screenRatio > ratio) {
            // Screen is wider than target -> Pillars
            val targetW = h * ratio
            val barW = (w - targetW) / 2
            canvas.drawRect(0f, 0f, barW, h, paint)
            canvas.drawRect(w - barW, 0f, w, h, paint)
        } else {
            // Screen is taller than target -> Letterbox
            val targetH = w / ratio
            val barH = (h - targetH) / 2
            canvas.drawRect(0f, 0f, w, barH, paint)
            canvas.drawRect(0f, h - barH, w, h, paint)
        }
    }
}
