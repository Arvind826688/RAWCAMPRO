package com.raw.camera.features

import android.hardware.camera2.CaptureRequest

enum class StabilizationMode {
    OFF,
    VIDEO,
    TRIPOD_LOCKED // Creates a "locked" shot effect
}

class OisManager {
    
    fun applyStabilization(
        builder: CaptureRequest.Builder,
        mode: StabilizationMode
    ) {
        when (mode) {
            StabilizationMode.OFF -> {
                builder.set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE, CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_OFF)
                builder.set(CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE, CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_OFF)
            }
            StabilizationMode.VIDEO -> {
                // Prefer Optical if available, else Digital
                // Logic usually: OIS ON + Digital OFF (for purists) OR Both
                // Simple implementation:
                builder.set(CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE, CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_ON)
                builder.set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE, CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_ON)
            }
            StabilizationMode.TRIPOD_LOCKED -> {
                 // Aggressive OIS without Digital cropping if possible.
                 // Specific vendor extensions usually needed for "Tripod Mode", 
                 // but standard API allows forcing OIS on.
                 builder.set(CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE, CaptureRequest.LENS_OPTICAL_STABILIZATION_MODE_ON)
                 builder.set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE, CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE_OFF)
            }
        }
    }
}
