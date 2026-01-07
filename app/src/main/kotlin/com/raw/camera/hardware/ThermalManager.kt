package com.raw.camera.hardware

import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.util.Log

/**
 * Monitors device thermal status (API 29+).
 * Triggers warnings or shutdowns to prevent overheating during 4K/RAW recording.
 */
class ThermalManager(private val context: Context) {

    interface Listener {
        fun onThermalWarning() // Moderate heat
        fun onThermalCritical() // Severe heat - shutdown immediately
    }

    var listener: Listener? = null
    private var powerManager: PowerManager? = null
    private var thermalListener: PowerManager.OnThermalStatusChangedListener? = null

    init {
        powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    }

    fun startMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            thermalListener = PowerManager.OnThermalStatusChangedListener { status ->
                handleThermalStatus(status)
            }
            powerManager?.addThermalStatusListener(context.mainExecutor, thermalListener!!)
            Log.d(TAG, "Thermal monitoring started.")
        } else {
            Log.w(TAG, "Thermal API not supported on this Android version.")
        }
    }

    fun stopMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && thermalListener != null) {
            powerManager?.removeThermalStatusListener(thermalListener!!)
            thermalListener = null
            Log.d(TAG, "Thermal monitoring stopped.")
        }
    }

    private fun handleThermalStatus(status: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        
        Log.i(TAG, "Thermal status changed: $status")
        
        when (status) {
            PowerManager.THERMAL_STATUS_MODERATE,
            PowerManager.THERMAL_STATUS_LIGHT -> {
         
            }
            PowerManager.THERMAL_STATUS_SEVERE -> {
                Log.w(TAG, "Thermal Status SEVERE! throttling or warning user.")
                listener?.onThermalWarning()
            }
            PowerManager.THERMAL_STATUS_CRITICAL,
            PowerManager.THERMAL_STATUS_EMERGENCY,
            PowerManager.THERMAL_STATUS_SHUTDOWN -> {
                Log.e(TAG, "Thermal Status CRITICAL! Shutting down recording.")
                listener?.onThermalCritical()
            }
            else -> {
                // NONE or NORMAL
            }
        }
    }

    companion object {
        private const val TAG = "ThermalManager"
    }
}
