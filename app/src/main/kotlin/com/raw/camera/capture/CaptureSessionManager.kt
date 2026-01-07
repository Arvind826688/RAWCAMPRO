package com.raw.camera.capture

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.*
import android.hardware.camera2.params.OutputConfiguration
import android.hardware.camera2.params.SessionConfiguration
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Surface
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class CaptureSessionManager(
    private val cameraDevice: CameraDevice,
    private val characteristics: CameraCharacteristics? = null
) {

    var captureSession: CameraCaptureSession? = null
    
    // Active surfaces for capture actions
    var activePreviewSurface: Surface? = null
    var activeJpegSurface: Surface? = null
    private var activeVideoSurface: Surface? = null
    private var activeRawSurface: Surface? = null
    
    // Background handler for capture callbacks
    private var backgroundHandler: Handler? = null

    // Default configuration
    var currentConfig: CaptureConfig = CaptureConfig(
        targetResolution = android.util.Size(1920, 1080),
        outputSurfaces = emptyList()
    )

    data class CaptureConfig(
        val targetResolution: android.util.Size,
        val outputSurfaces: List<Surface>,
        val frameRate: Int = 24,
        val rawFormat: Int = ImageFormat.RAW_SENSOR,
        val iso: Int = 100,
        val exposureTime: Long = 33_333_333L,
        val colorTemperature: Int = 6500,
        val focusMode: Int = CameraCharacteristics.CONTROL_AF_MODE_CONTINUOUS_VIDEO,
        val aeMeteringAreas: List<android.hardware.camera2.params.MeteringRectangle>? = null
    )
    
    /**
     * Sets the background handler for capture callbacks.
     */
    fun setBackgroundHandler(handler: Handler?) {
        this.backgroundHandler = handler
    }

    suspend fun createCaptureSession(
        surfaces: List<Surface>,
        jpegSurface: Surface? = null,
        videoSurface: Surface? = null,
        rawSurface: Surface? = null,
        handler: Handler? = null
    ): CameraCaptureSession = suspendCancellableCoroutine { cont ->
        
        // Store references
        this.activeJpegSurface = jpegSurface
        this.activeVideoSurface = videoSurface
        this.activeRawSurface = rawSurface
        this.backgroundHandler = handler
        
        // Update current config with surfaces
        currentConfig = currentConfig.copy(outputSurfaces = surfaces)

        try {
            @Suppress("DEPRECATION")
            cameraDevice.createCaptureSession(surfaces, object : CameraCaptureSession.StateCallback() {
                override fun onConfigured(session: CameraCaptureSession) {
                    captureSession = session
                    Log.d(TAG, "Camera capture session configured")
                    if (cont.isActive) {
                        cont.resume(session)
                    }
                }

                override fun onConfigureFailed(session: CameraCaptureSession) {
                    Log.e(TAG, "Camera capture session configuration failed")
                    if (cont.isActive) {
                        cont.resumeWithException(RuntimeException("Camera capture session configuration failed"))
                    }
                }
            }, handler)
        } catch (e: CameraAccessException) {
            if (cont.isActive) {
                cont.resumeWithException(e)
            }
        }
    }

    fun buildRawCaptureRequest(config: CaptureConfig): CaptureRequest {
        val builder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
        config.outputSurfaces.forEach { builder.addTarget(it) }

        // Disable all post-processing for RAW purity
        builder.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_OFF)
        builder.set(CaptureRequest.CONTROL_AWB_MODE, CameraMetadata.CONTROL_AWB_MODE_OFF)
        builder.set(CaptureRequest.EDGE_MODE, CameraMetadata.EDGE_MODE_OFF)
        builder.set(CaptureRequest.NOISE_REDUCTION_MODE, CameraMetadata.NOISE_REDUCTION_MODE_OFF)
        builder.set(CaptureRequest.SHADING_MODE, CameraMetadata.SHADING_MODE_OFF)
        builder.set(CaptureRequest.TONEMAP_MODE, CameraMetadata.TONEMAP_MODE_CONTRAST_CURVE)
        
        // Manual controls
        builder.set(CaptureRequest.SENSOR_SENSITIVITY, config.iso)
        builder.set(CaptureRequest.SENSOR_EXPOSURE_TIME, config.exposureTime)
        builder.set(CaptureRequest.CONTROL_AF_MODE, config.focusMode)
        
        // Target high frame quality
        builder.set(CaptureRequest.CONTROL_CAPTURE_INTENT, CameraMetadata.CONTROL_CAPTURE_INTENT_VIDEO_RECORD)

        // Enable Face Detection if supported
        if (characteristics != null) {
            val faceModes = characteristics.get(CameraCharacteristics.STATISTICS_INFO_AVAILABLE_FACE_DETECT_MODES)
            val faceMode = if (faceModes != null && faceModes.contains(CameraMetadata.STATISTICS_FACE_DETECT_MODE_SIMPLE)) {
                CameraMetadata.STATISTICS_FACE_DETECT_MODE_SIMPLE
            } else {
                CameraMetadata.STATISTICS_FACE_DETECT_MODE_OFF
            }
            builder.set(CaptureRequest.STATISTICS_FACE_DETECT_MODE, faceMode)
        }

        return builder.build()
    }
    
    /**
     * Build auto-exposure preview request - use this for normal preview!
     * This enables proper automatic exposure, white balance, and focus.
     */
    fun buildAutoExposurePreviewRequest(previewSurface: Surface): CaptureRequest {
        val builder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
        builder.addTarget(previewSurface)
        
        // CRITICAL: Enable auto exposure for proper daylight exposure!
        builder.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO)
        builder.set(CaptureRequest.CONTROL_AE_MODE, CameraMetadata.CONTROL_AE_MODE_ON)
        builder.set(CaptureRequest.CONTROL_AWB_MODE, CameraMetadata.CONTROL_AWB_MODE_AUTO)
        builder.set(CaptureRequest.CONTROL_AF_MODE, CameraMetadata.CONTROL_AF_MODE_CONTINUOUS_VIDEO)
        
        // Optional: Enable image stabilization if available
        builder.set(CaptureRequest.CONTROL_VIDEO_STABILIZATION_MODE, 
            CameraMetadata.CONTROL_VIDEO_STABILIZATION_MODE_ON)
        
        Log.d(TAG, "Built AUTO-EXPOSURE preview request (AE ON, AWB ON, AF CONTINUOUS)")
        return builder.build()
    }
    
    /**
     * Start auto-exposure preview on the given surface.
     */
    fun startAutoExposurePreview(previewSurface: Surface): Boolean {
        activePreviewSurface = previewSurface
        return try {
            val request = buildAutoExposurePreviewRequest(previewSurface)
            captureSession?.setRepeatingRequest(request, null, backgroundHandler)
            Log.d(TAG, "Started auto-exposure preview")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start auto-exposure preview", e)
            false
        }
    }
    
    /**
     * Captures a high-quality still while recording video.
     * Uses TEMPLATE_VIDEO_SNAPSHOT to avoid disrupting the video stream.
     */
    fun captureVideoSnapshot(imageReaderSurface: Surface) {
        try {
            val builder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_VIDEO_SNAPSHOT)
            builder.addTarget(imageReaderSurface)
            
            captureSession?.capture(builder.build(), null, backgroundHandler)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to capture video snapshot", e)
        }
    }

    fun startRawCapture(request: CaptureRequest): Int {
        return try {
            captureSession?.setRepeatingRequest(request, null, null) ?: -1
        } catch (e: CameraAccessException) {
            Log.e(TAG, "Failed to start capture", e)
            -1
        }
    }

    fun stopCapture() {
        try {
            captureSession?.stopRepeating()
            captureSession?.abortCaptures()
        } catch (e: CameraAccessException) {
            Log.e(TAG, "Failed to stop capture", e)
        }
    }

    suspend fun takePhoto(callback: (Boolean) -> Unit) {
        val jpegSurface = activeJpegSurface
        val previewSurface = activePreviewSurface
        val session = captureSession
        
        Log.d(TAG, "takePhoto: jpegSurface=$jpegSurface, previewSurface=$previewSurface, session=$session")
        
        if (jpegSurface == null) {
            Log.e(TAG, "No JPEG surface configured!")
            callback(false)
            return
        }
        
        if (session == null) {
            Log.e(TAG, "No capture session available!")
            callback(false)
            return
        }

        try {
            // Try using TEMPLATE_PREVIEW instead of TEMPLATE_STILL_CAPTURE
            // Some devices (Samsung) reject STILL_CAPTURE on certain configurations
            val builder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
            
            // Add both surfaces - preview for display continuity, JPEG for capture
            builder.addTarget(jpegSurface)
            previewSurface?.let { builder.addTarget(it) }
            
            // Auto settings for good exposure
            builder.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO)
            builder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
            builder.set(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_AUTO)
            builder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_AUTO)
            
            // JPEG settings
            builder.set(CaptureRequest.JPEG_QUALITY, 95.toByte())
            builder.set(CaptureRequest.JPEG_ORIENTATION, 0)
            
            Log.d(TAG, "Sending capture via TEMPLATE_PREVIEW...")
            
            session.capture(builder.build(), object : CameraCaptureSession.CaptureCallback() {
                override fun onCaptureStarted(session: CameraCaptureSession, request: CaptureRequest, timestamp: Long, frameNumber: Long) {
                    Log.d(TAG, "Capture started! frame=$frameNumber")
                }
                override fun onCaptureCompleted(session: CameraCaptureSession, request: CaptureRequest, result: TotalCaptureResult) {
                    Log.d(TAG, "Photo capture completed successfully!")
                    callback(true)
                }
                override fun onCaptureFailed(session: CameraCaptureSession, request: CaptureRequest, failure: CaptureFailure) {
                    Log.e(TAG, "Capture failed: reason=${failure.reason}, wasImageCaptured=${failure.wasImageCaptured()}")
                    // Even if capture "failed", the image might have been captured
                    callback(failure.wasImageCaptured())
                }
            }, backgroundHandler)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error taking photo", e)
            callback(false)
        }
    }
    
    fun startRecording() {
        val surface = activeVideoSurface
        if (surface == null) {
            Log.e(TAG, "No Video surface configured!")
            return
        }
        try {
            val builder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_RECORD)
            builder.addTarget(surface)
            
            // Add preview surface if available
            activePreviewSurface?.let { builder.addTarget(it) }
            
            captureSession?.setRepeatingRequest(builder.build(), null, backgroundHandler)
            Log.d(TAG, "startRecording: Recording started")
        } catch (e: Exception) {
            Log.e(TAG, "Start recording failed", e)
        }
    }
    
    fun stopRecording() {
        // Revert to preview-only request if preview surface is available
        try {
            activePreviewSurface?.let { previewSurface ->
                val builder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
                builder.addTarget(previewSurface)
                captureSession?.setRepeatingRequest(builder.build(), null, backgroundHandler)
            }
            Log.d(TAG, "stopRecording: Reverted to preview")
        } catch (e: Exception) {
            Log.e(TAG, "Stop recording failed", e)
        }
    }
    
    fun updateRepeatingRequest(request: CaptureRequest) {
        try {
            captureSession?.setRepeatingRequest(request, null, null)
        } catch (e: Exception) {
            Log.e(TAG, "Update repeating failed", e)
        }
    }
    
    /**
     * Updates the current configuration using a transform function.
     */
    fun updateConfig(transform: (CaptureConfig) -> CaptureConfig) {
        currentConfig = transform(currentConfig)
    }

    /**
     * Closes the session safely.
     * This method is idempotent and handles potential race conditions.
     */
    fun close() {
        try {
            captureSession?.abortCaptures()
            captureSession?.stopRepeating()
        } catch (e: Exception) {
            Log.w(TAG, "Swallowing exception during close: ${e.message}")
        }

        try {
            captureSession?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error closing session", e)
        } finally {
            captureSession = null
        }
    }

    companion object {
        private const val TAG = "CaptureSessionManager"
    }
}
