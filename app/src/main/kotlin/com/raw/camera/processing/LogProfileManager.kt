package com.raw.camera.processing

import kotlin.math.pow

enum class LogProfile(val displayName: String) {
    REC709("Rec.709 (Standard)"),
    SLOG3("S-Log3 (Flat)"),
    CLOG("C-Log (Cinema)"),
    LINEAR("Linear (RAW)")
}

class LogProfileManager {
    
    private var currentProfile: LogProfile = LogProfile.REC709
    
    fun setProfile(profile: LogProfile) {
        currentProfile = profile
    }
    
    fun getProfile(): LogProfile = currentProfile
    
    /**
     * Applies the current profile curve to a linear input value [0..1].
     */
    fun processSample(linearValue: Float): Float {
        return when (currentProfile) {
            LogProfile.SLOG3 -> DirectLogProcessor.toSLog3(linearValue)
            LogProfile.CLOG -> DirectLogProcessor.toCLog(linearValue)
            LogProfile.REC709 -> applyRec709Gamma(linearValue)
            LogProfile.LINEAR -> linearValue
        }
    }
    
    private fun applyRec709Gamma(linear: Float): Float {
        // Standard Rec.709 OETF
        // V = 4.5 * L (L < 0.018)
        // V = 1.099 * L^0.45 - 0.099 (L >= 0.018)
        return if (linear < 0.018f) {
            4.5f * linear
        } else {
            1.099f * linear.toDouble().pow(0.45).toFloat() - 0.099f
        }
    }
}
