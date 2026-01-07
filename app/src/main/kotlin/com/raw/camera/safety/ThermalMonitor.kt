package com.raw.camera.safety

import android.content.Context
import android.os.Build
import android.os.HardwarePropertiesManager
import android.os.PowerManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.max

enum class ThermalStatus {
    NORMAL,     // Green (< 40C)
    WARNING,    // Yellow (40-45C) - Suggest reducing quality
    CRITICAL,   // Red (45-48C) - Stop recording
    SHUTDOWN    // Black (> 48C) - App exit
}

class ThermalMonitor(private val context: Context) {

    private val hardwareManager = context.getSystemService(Context.HARDWARE_PROPERTIES_SERVICE) 
        as? HardwarePropertiesManager
    
    // Fallback if HardwarePropertiesManager is restricted (requires DEVICE_POWER permission often system-only)
    // In Android 10+, Thermal API (PowerManager) is preferred for non-system apps.
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    fun monitorTemperature(): Flow<ThermalStatus> = flow {
        while (true) {
            val status = checkThermalStatus()
            emit(status)
            delay(2000) // Check every 2 seconds
        }
    }

    private fun checkThermalStatus(): ThermalStatus {
        // Method 1: PowerManager (Android Q+) - Public API
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val status = powerManager.currentThermalStatus
            return when (status) {
                PowerManager.THERMAL_STATUS_NONE,
                PowerManager.THERMAL_STATUS_LIGHT -> ThermalStatus.NORMAL
                PowerManager.THERMAL_STATUS_MODERATE -> ThermalStatus.WARNING
                PowerManager.THERMAL_STATUS_SEVERE -> ThermalStatus.CRITICAL
                PowerManager.THERMAL_STATUS_CRITICAL,
                PowerManager.THERMAL_STATUS_EMERGENCY,
                PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalStatus.SHUTDOWN
                else -> ThermalStatus.NORMAL
            }
        }

        // Method 2: HardwarePropertiesManager (Requires specific permissions, often system/owner)
        // Kept as reference/fallback if we have permission
        val temp = getCpuTemperature()
        return when {
            temp > 48f -> ThermalStatus.SHUTDOWN
            temp > 45f -> ThermalStatus.CRITICAL
            temp > 40f -> ThermalStatus.WARNING
            else -> ThermalStatus.NORMAL
        }
    }

    private fun getCpuTemperature(): Float {
        return try {
            val temps = hardwareManager?.getDeviceTemperatures(
                HardwarePropertiesManager.DEVICE_TEMPERATURE_CPU,
                HardwarePropertiesManager.TEMPERATURE_CURRENT
            )
            temps?.maxOrNull() ?: 0f
        } catch (e: Exception) {
            0f
        }
    }
}
