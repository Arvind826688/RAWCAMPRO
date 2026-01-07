package com.raw.camera.ui.monitoring

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import com.raw.camera.processing.HistogramCalculator

class HistogramView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var histogramData: HistogramCalculator.HistogramData? = null
    
    private val paintR = Paint().apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 2f
        alpha = 200
    }
    
    private val paintG = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 2f
        alpha = 200
    }
    
    private val paintB = Paint().apply {
        color = Color.BLUE
        style = Paint.Style.STROKE
        strokeWidth = 2f
        alpha = 200
    }
    
    private val paintLuma = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f
        alpha = 180
    }

    private val pathR = Path()
    private val pathG = Path()
    private val pathB = Path()
    private val pathLuma = Path()

    fun updateData(data: HistogramCalculator.HistogramData) {
        this.histogramData = data
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val data = histogramData ?: return
        if (data.maxCount == 0) return

        val width = width.toFloat()
        val height = height.toFloat()
        
        pathR.reset()
        pathG.reset()
        pathB.reset()
        pathLuma.reset()
        
        val stepX = width / 256f
        
        for (i in 0 until 256) {
            val x = i * stepX
            val yR = height - (data.r[i] / data.maxCount.toFloat()) * height
            val yG = height - (data.g[i] / data.maxCount.toFloat()) * height
            val yB = height - (data.b[i] / data.maxCount.toFloat()) * height
            val yL = height - (data.luma[i] / data.maxCount.toFloat()) * height
            
            if (i == 0) {
                pathR.moveTo(x, yR)
                pathG.moveTo(x, yG)
                pathB.moveTo(x, yB)
                pathLuma.moveTo(x, yL)
            } else {
                pathR.lineTo(x, yR)
                pathG.lineTo(x, yG)
                pathB.lineTo(x, yB)
                pathLuma.lineTo(x, yL)
            }
        }
        
        canvas.drawPath(pathLuma, paintLuma)
        canvas.drawPath(pathR, paintR)
        canvas.drawPath(pathG, paintG)
        canvas.drawPath(pathB, paintB)
    }
}
