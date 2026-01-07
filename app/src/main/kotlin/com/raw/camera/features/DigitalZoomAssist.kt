package com.raw.camera.features

import android.graphics.Rect
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CaptureRequest

/**
 * Handles Digital Zoom with a "Punch-In" focus assist mode.
 */
class DigitalZoomAssist(private val activeArraySize: Rect) {

    private var currentZoomRatio = 1.0f
    private var isPunchInActive = false

    fun setZoom(ratio: Float) {
        currentZoomRatio = ratio.coerceAtLeast(1.0f)
    }

    /**
     * Toggles 100% crop (Punch-In) for focus checking.
     */
    fun togglePunchIn(enabled: Boolean) {
        isPunchInActive = enabled
    }

    fun applyToBuilder(builder: CaptureRequest.Builder) {
        val zoom = if (isPunchInActive) 4.0f else currentZoomRatio // 4x for punch-in check
        
        val width = activeArraySize.width()
        val height = activeArraySize.height()
        
        // Calculate crop region centered
        val newWidth = (width / zoom).toInt()
        val newHeight = (height / zoom).toInt()
        
        val dx = (width - newWidth) / 2
        val dy = (height - newHeight) / 2
        
        val cropRegion = Rect(dx, dy, dx + newWidth, dy + newHeight)
        
        builder.set(CaptureRequest.SCALER_CROP_REGION, cropRegion)
    }
}
