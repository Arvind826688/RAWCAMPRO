package com.raw.camera.processing

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

/**
 * Manages Panorama capture guidance.
 * Tracks yaw rotation to trigger captures at overlaps.
 */
class PanoramaEngine(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    
    // Accumulate rotation around Y axis
    private var accumulatedYaw = 0f
    private var lastTimestamp = 0L
    private val captureThresholdDegrees = 15f // Snap every 15 degrees
    
    private var onCaptureNeeded: (() -> Unit)? = null

    fun start(onCapture: () -> Unit) {
        accumulatedYaw = 0f
        lastTimestamp = 0L
        onCaptureNeeded = onCapture
        sensorManager.registerListener(this, gyro, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        onCaptureNeeded = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (lastTimestamp != 0L) {
            val dt = (event.timestamp - lastTimestamp) * 1.0f / 1000000000.0f // ns to s
            val omegaY = event.values[1] // Rate of rotation around Y rad/s
            
            val deltaAngle = Math.toDegrees(omegaY * dt.toDouble()).toFloat()
            accumulatedYaw += deltaAngle
            
            if (abs(accumulatedYaw) >= captureThresholdDegrees) {
                onCaptureNeeded?.invoke()
                accumulatedYaw = 0f // Reset for next segment
            }
        }
        lastTimestamp = event.timestamp
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
