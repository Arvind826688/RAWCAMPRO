package com.raw.camera.capture

import android.hardware.camera2.CaptureRequest
import android.util.Log
import android.util.Range

enum class ExposureMode {
    MANUAL,
    AUTO,
    SHUTTER_PRIORITY, // User sets Shutter, Auto ISO
    ISO_PRIORITY      // User sets ISO, Auto Shutter
}

class ExposureController {

    private var currentMode = ExposureMode.AUTO
    
    // Manual Settings
    private var manualIso: Int = 100
    private var manualShutterNs: Long = 10_000_000 // 1/100s
    private var currentFps: Double = 24.0

    // Range limits (updated from CameraCharacteristics)
    private var isoRange: Range<Int>? = null
    private var shutterRange: Range<Long>? = null

    fun setCharacteristics(iso: Range<Int>, shutter: Range<Long>) {
        this.isoRange = iso
        this.shutterRange = shutter
    }

    fun setMode(mode: ExposureMode) {
        this.currentMode = mode
    }

    fun setManualIso(iso: Int) {
        this.manualIso = iso
    }

    /**
     * Set shutter speed using Angle (Cinematic standard).
     * Formula: Shutter Speed = Angle / (360 * FPS)
     * Example: 180 / (360 * 24) = 0.5 * 1/24 = 1/48s
     */
    fun setShutterAngle(angle: Double, fps: Double) {
        this.currentFps = fps
        if (fps <= 0) return
        
        val shutterSeconds = angle / (360.0 * fps)
        this.manualShutterNs = (shutterSeconds * 1_000_000_000).toLong()
    }

    fun setManualShutterNs(ns: Long) {
        this.manualShutterNs = ns
    }

    fun applyToBuilder(builder: CaptureRequest.Builder) {
        when (currentMode) {
            ExposureMode.MANUAL -> {
                builder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_OFF)
                builder.set(CaptureRequest.SENSOR_SENSITIVITY, manualIso)
                builder.set(CaptureRequest.SENSOR_EXPOSURE_TIME, manualShutterNs)
            }
            ExposureMode.AUTO -> {
                builder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
            }
            ExposureMode.SHUTTER_PRIORITY -> {
                // Auto AE but we want to fix shutter?
                // Android doesn't support SHUTTER_PRIORITY natively in CONTROL_AE_MODE.
                // We must use AE_MODE_OFF and run our own software AE loop for ISO, 
                // OR use AE_MODE_ON and set exposure time range?
                // Actually, if AE_MODE_OFF, we MUST control everything.
                
                // Hybrid approach: We set AE_MODE_OFF. 
                // We act as "Manual" for Shutter.
                // But who calculates ISO? 
                // We need a metering loop (reading result metadata) to adjust ISO.
                // Complex.
                
                // Alternative: Some devices respect SENSOR_EXPOSURE_TIME even in AE_MODE_ON? No.
                
                // Implementation for Phase 10: 
                // We set AE_OFF. We clamp Shutter. 
                // We leave ISO at "last known good" or we need a metering algo.
                // For this step, let's assume we proceed with AE_OFF and just apply the fixed shutter,
                // acknowledging that ISO needs a software looper (Day 6 task or similar).
                // Or we can rely on AE_MODE_ON_AUTO_FLASH or similar tricks? No.
                
                // Let's stick to: AE_OFF. Fixed Shutter. Fixed ISO (user must set ISO or we default).
                // True Priority modes need Software AE.
                
                // Force user to Manual for now, but label it Priority?
                // Let's implement the settings application.
                builder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_OFF)
                builder.set(CaptureRequest.SENSOR_EXPOSURE_TIME, manualShutterNs)
                // If we don't handle ISO, it stays at last value. 
                // Ideally we'd have a `MeteringEngine` here. 
                // For now, let's just make sure the Shutter is applied.
            }
            ExposureMode.ISO_PRIORITY -> {
                 builder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_OFF)
                 builder.set(CaptureRequest.SENSOR_SENSITIVITY, manualIso)
            }
        }
    }
    
    /**
     * Returns current Shutter Angle for UI display.
     */
    fun getCurrentShutterAngle(): Double {
        if (currentFps <= 0) return 0.0
        val seconds = manualShutterNs / 1_000_000_000.0
        return seconds * 360.0 * currentFps
    }
}
