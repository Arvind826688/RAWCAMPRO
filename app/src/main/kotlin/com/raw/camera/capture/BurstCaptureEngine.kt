package com.raw.camera.capture

import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CaptureRequest
import android.os.Handler
import android.util.Log

/**
 * Manages high-speed burst capture.
 * Optimized for throughput.
 */
class BurstCaptureEngine {

    private var isBursting = false

    /**
     * Starts a continuous burst.
     * @param requestBuilder Template request.
     * @param maxImages Optional limit (0 = infinite).
     */
    fun startBurst(
        session: CameraCaptureSession,
        requestBuilder: CaptureRequest.Builder,
        handler: Handler?,
        maxImages: Int = 0
    ) {
        if (isBursting) return
        isBursting = true
        
        try {
            // For true high speed, we use setRepeatingRequest.
            // captureBurst is better for specific sets (like AEB).
            // For "Hold shutter to spray", repeating request is efficient.
            
            // We might want to tag them or use a specific callback to count frames.
            val request = requestBuilder.build()
            
            session.setRepeatingRequest(request, object : CameraCaptureSession.CaptureCallback() {
                var counted = 0
                override fun onCaptureCompleted(
                    session: CameraCaptureSession,
                    request: CaptureRequest,
                    result: android.hardware.camera2.TotalCaptureResult
                ) {
                    super.onCaptureCompleted(session, request, result)
                    counted++
                    if (maxImages > 0 && counted >= maxImages) {
                        stopBurst(session)
                    }
                }
            }, handler)
            
        } catch (e: Exception) {
            Log.e("BurstCaptureEngine", "Failed to start burst", e)
            isBursting = false
        }
    }

    fun stopBurst(session: CameraCaptureSession) {
        if (!isBursting) return
        try {
            session.stopRepeating()
            // restore preview?
            isBursting = false
        } catch (e: Exception) {
            Log.e("BurstCaptureEngine", "Failed to stop burst", e)
        }
    }
}
