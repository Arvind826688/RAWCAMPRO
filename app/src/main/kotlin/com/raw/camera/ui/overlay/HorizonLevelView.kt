package com.raw.camera.ui.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.AttributeSet
import android.view.View
import kotlin.math.abs

/**
 * Renders a virtual horizon line to assist with leveling.
 * Uses SensorManager.TYPE_ROTATION_VECTOR for accurate orientation.
 */
class HorizonLevelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs), SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    
    private val linePaint = Paint().apply {
        color = Color.WHITE
        strokeWidth = 4f
        style = Paint.Style.STROKE
    }

    private var currentRoll: Float = 0f // Degrees
    private var isLevel: Boolean = false

    fun start() {
        rotationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)
            
            // Orientation[2] is Roll in radians
            val rollRad = orientation[2]
            currentRoll = Math.toDegrees(rollRad.toDouble()).toFloat()
            
            // Check level (tolerance +/- 1 degree)
            val wasLevel = isLevel
            isLevel = abs(currentRoll) < 1.0f || abs(abs(currentRoll) - 180f) < 1.0f 
            
            if (wasLevel != isLevel) {
                // Determine color
                linePaint.color = if (isLevel) Color.GREEN else Color.WHITE
                linePaint.strokeWidth = if (isLevel) 6f else 4f
            }
            
            invalidate()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val cx = width / 2f
        val cy = height / 2f
        val lineLength = width * 0.6f
        
        // Save logic to rotate canvas
        canvas.save()
        // We rotate the canvas opposite to the phone roll to keep line horizontal to the world
        // Actually, to show "Level", we want the line to represent the HORIZON. 
        // If phone tilts right (Roll > 0), Horizon appears to tilt Left relative to screen.
        // So we rotate by -Roll.
        canvas.rotate(-currentRoll, cx, cy)
        
        canvas.drawLine(cx - lineLength / 2, cy, cx + lineLength / 2, cy, linePaint)
        
        canvas.restore()
    }
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stop()
    }
}
