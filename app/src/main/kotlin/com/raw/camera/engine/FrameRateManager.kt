package com.raw.camera.engine

import android.hardware.camera2.CaptureRequest
import android.util.Range

class FrameRateManager {

    /**
     * Tries to find the closest AE Range for a target FPS.
     * Note: Android Camera2 uses Integer ranges. 23.976 is not strictly representable.
     * Usually 24fps range [24, 24] or [12, 24] covers it.
     * For true fractional, HAL usually handles it if AE mode is configured right, 
     * or we use [24, 24] and rely heavily on timestamps.
     */
    fun setTargetFps(
        builder: CaptureRequest.Builder,
        targetFps: Double,
        availableRanges: Array<Range<Int>>
    ) {
        val targetInt = kotlin.math.round(targetFps).toInt()
        
        // Find optimal range: [target, target] for constant frame rate
        val fixedRange = availableRanges.find { it.lower == targetInt && it.upper == targetInt }
        
        if (fixedRange != null) {
            builder.set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE, fixedRange)
        } else {
             // Fallback: [something, target]
             val variableRange = availableRanges.find { it.upper == targetInt }
             if (variableRange != null) {
                 builder.set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE, variableRange)
             }
        }
        
        // Frame Duration logic (Manual Sensor control) if AE doesn't cooperate
        // nanoseconds = 1e9 / targetFps
        // builder.set(CaptureRequest.SENSOR_FRAME_DURATION, (1_000_000_000.0 / targetFps).toLong())
    }
}
