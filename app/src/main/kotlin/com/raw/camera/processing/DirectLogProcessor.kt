package com.raw.camera.processing

import kotlin.math.log10
import kotlin.math.pow

object DirectLogProcessor {

    /**
     * Converts linear sensor data (0.0 - 1.0) to S-Log3.
     * Based on standard Sony S-Log3 formula.
     */
    fun toSLog3(linear: Float): Float {
        // Reflection: 0.18 (18% grey) -> 0.41 logs
        // S-Log3 aims to maximize dynamic range allocation.
        return if (linear >= 0.01125000f) {
            (420.0f + log10((linear + 0.01f) / (0.18f + 0.01f)) * 261.5f) / 1023.0f
        } else {
            (linear * (171.2102946929f * 0.95f) + 95.0f) / 1023.0f
        }
    }

    /**
     * Converts linear sensor data to C-Log (Canon Log).
     * Approximate implementation for demonstration.
     */
    fun toCLog(linear: Float): Float {
        // Standard equation usually: Output = a * log10(b * Linear + c) + d
        val cut = 0.0126213878f
        val slope = 5.6f // Toe slope (simplified)
        val offset = 0.08f // Black offset

        // Main curve coefficients for demo
        val a = 0.52f
        val b = 0.9f // Multiplier
        val c = 0.1f // Offset inside log

        return if (linear > cut) {
            a * log10(b * linear + c) + 0.3f // Normalized
        } else {
            linear * slope + offset
        }
    }

    // Inverse functions usually needed for LUT generation or playback (Linearizing)
    
    fun fromSLog3(log: Float): Float {
        return if (log >= 171.2102946929f / 1023.0f) { // Approximately check toe
             val t = (log * 1023.0f - 420.0f) / 261.5f
             (10.0.pow(t.toDouble()) * (0.18 + 0.01) - 0.01).toFloat()
        } else {
            (log * 1023.0f - 95.0f) / (171.2102946929f * 0.95f)
        }
    }
}
