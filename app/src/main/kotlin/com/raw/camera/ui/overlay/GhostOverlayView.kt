package com.raw.camera.ui.overlay

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

/**
 * Overlay for Ghost Image (Stop Motion / Alignment helper).
 */
class GhostOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var ghostBitmap: Bitmap? = null
    private val paint = Paint().apply {
        alpha = 100 // 0-255, ~40% opacity
    }

    fun setGhostImage(bitmap: Bitmap?) {
        ghostBitmap = bitmap
        invalidate()
    }

    fun setOpacity(value: Float) { // 0.0 to 1.0
        paint.alpha = (value * 255).toInt().coerceIn(0, 255)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        ghostBitmap?.let {
            // Draw scaled to fit view
            val srcRect = android.graphics.Rect(0, 0, it.width, it.height)
            val dstRect = android.graphics.Rect(0, 0, width, height)
            canvas.drawBitmap(it, srcRect, dstRect, paint)
        }
    }
}
