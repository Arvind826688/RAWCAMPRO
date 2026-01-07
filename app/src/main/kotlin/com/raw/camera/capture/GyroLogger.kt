package com.raw.camera.capture

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.io.File
import java.io.BufferedWriter
import java.io.FileWriter

class GyroLogger(context: Context) : SensorEventListener {
    
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gyro: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val accel: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    
    private var writer: BufferedWriter? = null
    private var isRecording = false
    private var startTime: Long = 0

    fun startLogging(outputFile: File) {
        if (isRecording) return
        
        try {
            writer = BufferedWriter(FileWriter(outputFile))
            writer?.write("Timestamp,GyroX,GyroY,GyroZ,AccelX,AccelY,AccelZ\n")
            
            startTime = System.nanoTime()
            isRecording = true
            
            sensorManager.registerListener(this, gyro, SensorManager.SENSOR_DELAY_FASTEST)
            sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_FASTEST)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopLogging() {
        isRecording = false
        sensorManager.unregisterListener(this)
        try {
            writer?.flush()
            writer?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!isRecording || event == null || writer == null) return
        
        // CSV Format: T(ms), x, y, z
        // Combining Gyro/Accel in one stream is tricky if rates differ.
        // Usually best to log individually or Sync.
        // For Gyroflow: Quaternion or Raw Gyro/Accel at high rate.
        
        val t = (event.timestamp - startTime) / 1000000.0 // ms
        
        try {
            if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                writer?.write(String.format("%.3f,G,%.5f,%.5f,%.5f\n", t, event.values[0], event.values[1], event.values[2]))
            } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                 writer?.write(String.format("%.3f,A,%.5f,%.5f,%.5f\n", t, event.values[0], event.values[1], event.values[2]))
            }
        } catch (e: Exception) {
            // Ignore write error
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
