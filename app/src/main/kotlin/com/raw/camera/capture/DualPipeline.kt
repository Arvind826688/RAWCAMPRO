package com.raw.camera.capture

import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.params.OutputConfiguration
import android.hardware.camera2.params.SessionConfiguration
import android.os.Build
import android.view.Surface
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Manages the multi-stream pipeline:
 * 1. Preview (Viewfinder)
 * 2. RAW (ImageReader -> McrawWriter)
 * 3. Proxy (MediaCodec -> MP4)
 */
class DualPipeline(
    private val camera: CameraDevice,
    private val executor: Executor
) {

    private var captureSession: CameraCaptureSession? = null

    suspend fun createSession(
        previewSurface: Surface,
        rawSurface: Surface,
        proxySurface: Surface? // Optional, might be null if Proxy disabled
    ): CameraCaptureSession = suspendCancellableCoroutine { cont ->
        
        val targets = mutableListOf<Surface>(previewSurface, rawSurface)
        proxySurface?.let { targets.add(it) }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val configs = targets.map { OutputConfiguration(it) }
            val sessionConfig = SessionConfiguration(
                SessionConfiguration.SESSION_REGULAR,
                configs,
                executor,
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        captureSession = session
                        cont.resume(session)
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {
                        cont.resumeWithException(RuntimeException("Camera Session Configuration Failed"))
                    }
                }
            )
            camera.createCaptureSession(sessionConfig)
        } else {
            // Fallback for older APIs (though MinSDK=30 should assume Android 11, so SessionConfig is safe)
            @Suppress("DEPRECATION")
            camera.createCaptureSession(targets, object : CameraCaptureSession.StateCallback() {
                 override fun onConfigured(session: CameraCaptureSession) {
                        captureSession = session
                        cont.resume(session)
                 }
                 override fun onConfigureFailed(session: CameraCaptureSession) {
                        cont.resumeWithException(RuntimeException("Camera Session Configuration Failed (Legacy)"))
                 }
            }, null) // Handler handled by callback on current thread or main if null, but Executor preferred
        }
    }

    fun createRecordRequest(
        previewSurface: Surface,
        rawSurface: Surface,
        proxySurface: Surface?
    ): CaptureRequest.Builder {
        // TEMPLATE_RECORD is usually best for stable frame rate, 
        // but for RAW sometimes TEMPLATE_MANUAL is needed if we control everything.
        // Let's use PREVIEW for viewfinder + manual controls override.
        // Actually, TEMPLATE_RECORD is standard for video.
        val builder = camera.createCaptureRequest(CameraDevice.TEMPLATE_RECORD)
        
        builder.addTarget(previewSurface)
        builder.addTarget(rawSurface)
        proxySurface?.let { builder.addTarget(it) }
        
        // Optimizing for Video
        builder.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO)
        
        return builder
    }
}
