package com.raw.camera.features

import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CaptureRequest
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.pow

/**
 * Handles automated Rack Focus pulls with easing.
 */
class FocusPuller(
    private val session: CameraCaptureSession,
    private val requestBuilder: CaptureRequest.Builder
) {
    private var pullJob: Job? = null
    
    /**
     * Starts a focus pull operation.
     * @param fromDistance Start focus distance in diopters (0.0 = infinity).
     * @param toDistance End focus distance.
     * @param durationMs Duration of the pull in milliseconds.
     * @param scope CoroutineScope to run the animation.
     */
    fun startPull(
        fromDistance: Float,
        toDistance: Float,
        durationMs: Long,
        scope: CoroutineScope
    ) {
        pullJob?.cancel()
        
        pullJob = scope.launch(Dispatchers.Default) {
             val startTime = System.currentTimeMillis()
             
             while (isActive) {
                 val now = System.currentTimeMillis()
                 val elapsed = now - startTime
                 val progress = (elapsed / durationMs.toFloat()).coerceIn(0f, 1f)
                 
                 // Easing (Ease In-Out Quad)
                 val eased = if (progress < 0.5f) {
                     2 * progress * progress
                 } else {
                     1 - (-2 * progress + 2).pow(2) / 2
                 }
                 
                 val currentFocus = fromDistance + (toDistance - fromDistance) * eased
                 
                 applyFocus(currentFocus)
                 
                 if (progress >= 1f) break
                 
                 delay(16) // ~60fps updates
             }
        }
    }
    
    private fun applyFocus(distance: Float) {
        try {
            requestBuilder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
            requestBuilder.set(CaptureRequest.LENS_FOCUS_DISTANCE, distance)
            session.setRepeatingRequest(requestBuilder.build(), null, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun cancel() {
        pullJob?.cancel()
    }
}
