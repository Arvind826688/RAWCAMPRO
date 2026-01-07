package com.raw.camera.capture

import android.hardware.camera2.CaptureRequest

/**
 * Manages Focus Bracketing (Focus Stacking).
 * Generates a sequence of CaptureRequests with varying focus distances.
 */
class FocusBracketingManager {

    /**
     * Generates a burst of requests for focus stacking.
     * @param baseBuilder The template builder (configured for current scene).
     * @param startDistance Start focus distance in diopters (0.0 = infinity).
     * @param endDistance End focus distance in diopters.
     * @param stepCount Number of focus steps to capture.
     */
    fun generateFocusBracketRequests(
        baseBuilder: CaptureRequest.Builder,
        startDistance: Float,
        endDistance: Float,
        stepCount: Int
    ): List<CaptureRequest> {
        val requests = mutableListOf<CaptureRequest>()
        
        val stepSize = if (stepCount > 1) {
            (endDistance - startDistance) / (stepCount - 1)
        } else {
            0f
        }
        
        for (i in 0 until stepCount) {
            val focusDist = startDistance + (stepSize * i)
            
            // Set Manual Focus
            baseBuilder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
            baseBuilder.set(CaptureRequest.LENS_FOCUS_DISTANCE, focusDist)
            
            baseBuilder.setTag("FOCUS_STACK_$i")
            requests.add(baseBuilder.build())
        }
        
        return requests
    }

    /**
     * Executes a focus stack capture sequence.
     */
    fun captureStack(
        session: android.hardware.camera2.CameraCaptureSession,
        jpegSurface: android.view.Surface
    ) {
        try {
            val device = session.device
            val builder = device.createCaptureRequest(android.hardware.camera2.CameraDevice.TEMPLATE_STILL_CAPTURE)
            builder.addTarget(jpegSurface)
            
            // Generate stack: 0.0 (Inf) to 10.0 (10cm)
            val requests = generateFocusBracketRequests(
                baseBuilder = builder,
                startDistance = 0.0f,
                endDistance = 10.0f,
                stepCount = 5
            )
            
            session.captureBurst(requests, null, null)
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
