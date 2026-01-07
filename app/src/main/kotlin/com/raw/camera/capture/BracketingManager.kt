package com.raw.camera.capture

import android.hardware.camera2.CaptureRequest
import android.util.Range
import android.util.Rational

/**
 * Manages Auto Exposure Bracketing (AEB).
 * Generates a sequence of CaptureRequests with varying exposure values.
 */
class BracketingManager {

    /**
     * Generates a burst of requests for AEB.
     * @param baseBuilder The template builder (configured for current scene).
     * @param stepEv The EV step size (e.g., 1.0 or 0.5 or 2.0).
     * @param frameCount Total frames (must be odd: 3, 5, 7). Center is 0 EV.
     * @param currentIso The fixed ISO to use (so only Shutter varies).
     * @param baseShutterNs The base exposure time in nanoseconds (0 EV).
     */
    fun generateAebRequests(
        baseBuilder: CaptureRequest.Builder,
        stepEv: Float,
        frameCount: Int,
        currentIso: Int,
        baseShutterNs: Long
    ): List<CaptureRequest> {
        val requests = mutableListOf<CaptureRequest>()
        
        // Ensure odd number for symmetry (-2, -1, 0, +1, +2)
        val count = if (frameCount % 2 == 0) frameCount + 1 else frameCount
        val centerIndex = count / 2
        
        for (i in 0 until count) {
            val offsetSteps = i - centerIndex
            val evShift = offsetSteps * stepEv
            
            // Calculate new shutter speed
            // +1 EV = 2x Time
            // -1 EV = 0.5x Time
            // Time = Base * 2^EV
            val multiplier = Math.pow(2.0, evShift.toDouble())
            val targetShutter = (baseShutterNs * multiplier).toLong()
            
            // Build request
            // We need to clone the builder for each request, 
            // but Builder doesn't implement Cloneable nicely in standard API.
            // In Android Camera2, you usually keep one builder and modify it, 
            // building requests sequentially.
            
            // Set Manual Mode
            baseBuilder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_OFF)
            baseBuilder.set(CaptureRequest.SENSOR_SENSITIVITY, currentIso)
            baseBuilder.set(CaptureRequest.SENSOR_EXPOSURE_TIME, targetShutter)
            
            // Tag it so we know it's part of a bracket? 
            baseBuilder.setTag("AEB_FRAME_$i")
            
            requests.add(baseBuilder.build())
        }
        
        return requests
    }
    
    /**
     * Alternative for Auto Mode using Exposure Compensation
     * (If device supports it and we want to rely on HAL)
     */
    fun generateAutoAebRequests(
        baseBuilder: CaptureRequest.Builder,
        stepEv: Int, // Compensation steps usually integers
        frameCount: Int,
        controlAeCompensationStep: Rational
    ): List<CaptureRequest> {
         val requests = mutableListOf<CaptureRequest>()
         // Simplified logic for Phase 13: stick to Manual Shutter Bracketing for precision
         return requests
    }
    
    // Helper class since Rational isn't standard in Kotlin stdlib (it's Android)
    // using android.util.Rational

    /**
     * Executes an AEB sequence.
     */
    fun captureAEB(
        session: android.hardware.camera2.CameraCaptureSession,
        jpegSurface: android.view.Surface,
        baseExposureNs: Long
    ) {
         try {
             val device = session.device
             val builder = device.createCaptureRequest(android.hardware.camera2.CameraDevice.TEMPLATE_STILL_CAPTURE)
             builder.addTarget(jpegSurface)
             
             // Generate 3 shots: -1, 0, +1 EV
             val requests = generateAebRequests(
                 baseBuilder = builder,
                 stepEv = 1.0f,
                 frameCount = 3,
                 currentIso = 100, // Fixed for simplicity or get from current config
                 baseShutterNs = baseExposureNs
             )
             
             session.captureBurst(requests, null, null)
             
         } catch (e: Exception) {
             e.printStackTrace()
         }
    }
}
