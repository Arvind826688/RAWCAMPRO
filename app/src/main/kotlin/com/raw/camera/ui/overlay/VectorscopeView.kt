package com.raw.camera.ui.overlay

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visualizes UV Chrominance.
 * Processing typically happens in a Shader or via Renderscript/Vulkan due to speed.
 * This View renders the *results* (a heatmap bitmap) or simulates it for CPU path.
 */
class VectorscopeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint()
    private var vectorscopeBitmap: Bitmap? = null

    // Grid lines for standard I/Q axes and Skin Tone line
    private val gridPaint = Paint().apply {
        color = Color.DKGRAY
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    
    private val skinLinePaint = Paint().apply {
        color = Color.parseColor("#FFCC99") // Skin approx
        strokeWidth = 2f
    }

    fun updateData(uvBitmap: Bitmap) {
        this.vectorscopeBitmap = uvBitmap
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = width.coerceAtMost(height) / 2f - 10f

        // Draw Background Circle
        canvas.drawCircle(cx, cy, radius, gridPaint)
        
        // Draw Skin Tone Line (approx angle 123 degrees?)
        // Standard skin tone vector is around 11 o'clock.
        // U = -0.1, V = 0.4 approx (normalized)
        // Let's draw a line.
        val skinAngle = Math.toRadians(115.0) // Approx
        val ex = cx + radius * cos(skinAngle).toFloat()
        val ey = cy - radius * sin(skinAngle).toFloat() // Y up is negative
        canvas.drawLine(cx, cy, ex, ey, skinLinePaint)

        // Draw Heatmap
        vectorscopeBitmap?.let {
            // Usually this bitmap is transparent with white dots at UV coordinates
            val dstRect = android.graphics.Rect(0, 0, width, height)
            canvas.drawBitmap(it, null, dstRect, paint)
        }
    }
}
