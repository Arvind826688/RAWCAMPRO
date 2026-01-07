package com.raw.camera.ui.audio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class AudioMeterView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var dbLevel: Double = -60.0
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    // Zone colors
    private val colorSafe = Color.GREEN
    private val colorCaution = Color.YELLOW
    private val colorClip = Color.RED
    private val colorBg = Color.DKGRAY

    fun updateLevel(db: Double) {
        this.dbLevel = db
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val width = width.toFloat()
        val height = height.toFloat()
        
        // Background track
        paint.color = colorBg
        canvas.drawRect(0f, 0f, width, height, paint)
        
        // Calculate bar width based on dB
        // Range: -60 to 0
        // Fraction: (db + 60) / 60
        // Example: -12db -> 48/60 = 0.8
        
        val fraction = ((dbLevel + 60) / 60.0).toFloat().coerceIn(0f, 1f)
        val barWidth = width * fraction
        
        // Determine Color
        paint.color = when {
            dbLevel > -3.0 -> colorClip
            dbLevel > -12.0 -> colorCaution
            else -> colorSafe
        }
        
        rect.set(0f, 0f, barWidth, height)
        canvas.drawRect(rect, paint)
        
        // Draw markers/ticks (Optional polish)
        // -12dB Mark
        paint.color = Color.WHITE
        paint.strokeWidth = 2f
        val x12 = ((-12 + 60) / 60f) * width
        canvas.drawLine(x12, 0f, x12, height, paint)
        
        // -3dB Mark
        val x3 = ((-3 + 60) / 60f) * width
        canvas.drawLine(x3, 0f, x3, height, paint)
    }
}
