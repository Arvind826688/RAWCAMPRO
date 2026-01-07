package com.raw.camera.optimization

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class QualityProfile {
    HIGH_14BIT,
    MEDIUM_12BIT,
    LOW_10BIT
}

class PerformanceTuner(private val context: Context) {
    
    private val _currentProfile = MutableStateFlow(QualityProfile.HIGH_14BIT)
    val currentProfile: StateFlow<QualityProfile> = _currentProfile
    
    fun onBufferPressure(pressurePercent: Int) {
        // Dynamic Throttling Logic
        when {
            pressurePercent > 90 -> {
                // Critical: Drop to 10-bit immediately
                if (_currentProfile.value != QualityProfile.LOW_10BIT) {
                    _currentProfile.value = QualityProfile.LOW_10BIT
                }
            }
            pressurePercent > 75 -> {
                // Warning: Drop to 12-bit
                if (_currentProfile.value == QualityProfile.HIGH_14BIT) {
                     _currentProfile.value = QualityProfile.MEDIUM_12BIT
                }
            }
            pressurePercent < 50 -> {
                // Recovery: Can go back up (optional, risky during take)
            }
        }
    }
}
