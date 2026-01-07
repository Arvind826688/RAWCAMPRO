package com.raw.camera.optimization

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay

class BatteryManager(private val context: Context) {

    data class BatteryState(
        val levelPercent: Int,
        val isCharging: Boolean,
        val isLow: Boolean
    )

    fun monitorBattery(): Flow<BatteryState> = flow {
        while (true) {
            val state = getBatteryState()
            emit(state)
            delay(5000) // Check every 5 seconds
        }
    }

    private fun getBatteryState(): BatteryState {
        val iFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus = context.registerReceiver(null, iFilter)
        
        val level = batteryStatus?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) ?: -1
        
        val batteryPct = if (level != -1 && scale != -1) {
            (level * 100 / scale.toFloat()).toInt()
        } else {
            0
        }
        
        val status = batteryStatus?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == android.os.BatteryManager.BATTERY_STATUS_CHARGING ||
                         status == android.os.BatteryManager.BATTERY_STATUS_FULL

        // Consider "Low" if < 15% and not charging
        val isLow = batteryPct <= 15 && !isCharging

        return BatteryState(batteryPct, isCharging, isLow)
    }
}
