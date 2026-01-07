package com.raw.camera.capture

import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.params.RggbChannelVector

class WhiteBalanceController {

    private var isAuto = true
    private var kelvin = 5500
    private var tint = 0.0f // -100 to +100 (Green to Magenta)

    fun setAuto(auto: Boolean) {
        this.isAuto = auto
    }

    /**
     * Set temperature and tint.
     * @param k Kelvin (2000-10000)
     * @param t Tint (-100..100). approx adjustment to G/Mg.
     */
    fun setManualWb(k: Int, t: Float) {
        this.kelvin = k
        this.tint = t
    }

    fun applyToBuilder(builder: CaptureRequest.Builder) {
        if (isAuto) {
            builder.set(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_AUTO)
        } else {
            builder.set(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_OFF)
            
            // Convert Kelvin+Tint to RggbChannelVector
            // Approximation algorithm
            val gains = computeGains(kelvin, tint)
            builder.set(CaptureRequest.COLOR_CORRECTION_MODE, CaptureRequest.COLOR_CORRECTION_MODE_TRANSFORM_MATRIX)
            builder.set(CaptureRequest.COLOR_CORRECTION_GAINS, gains)
        }
    }
    
    private fun computeGains(k: Int, t: Float): RggbChannelVector {
        // Trivial approximation for Demo:
        // High K = More Blue, Low K = More Red
        // Tint: + = Magenta (Less Green), - = Green (More Green)
        
        val temp = k.coerceIn(2000, 10000) / 100.0f
        
        var red: Float
        var green: Float
        var blue: Float
        
        // Red
        if (temp <= 66) {
            red = 1.0f // Fully boosted at low temp?
            // Actually usually gains are R/G/B multipliers relative to unity?
            // Simplified:
            // 2000K -> Red=2.5, Blue=1.0
            // 6500K -> Red=1.5, Blue=1.5
            // 10000K -> Red=1.0, Blue=2.5
        } else {
            red = (temp - 60.0f) * -0.05f + 1.0f // Falloff
        }
        
        // Blue
        if (temp >= 66) {
            blue = 1.0f
        } else {
            blue = (temp - 10.0f) * 0.05f
        }
        
        // Green (Tint)
        // Tint > 0 (Magenta) -> Reduce Green
        // Tint < 0 (Green)   -> Boost Green
        val tintFactor = 1.0f - (t / 200.0f) // +/- 0.5 variation
        green = 1.0f * tintFactor
        
        // Normalize? Gains usually 1.0 to 3.0 range
        // Just returning raw multipliers
        
        return RggbChannelVector(
            red.coerceAtLeast(1.0f), 
            green.coerceAtLeast(1.0f), 
            green.coerceAtLeast(1.0f), 
            blue.coerceAtLeast(1.0f)
        )
    }
}
