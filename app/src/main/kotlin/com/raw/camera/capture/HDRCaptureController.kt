package com.raw.camera.capture

import android.hardware.camera2.*
import android.hardware.camera2.params.DynamicRangeProfiles
import android.hardware.camera2.params.OutputConfiguration
import android.hardware.camera2.params.SessionConfiguration
import android.os.Build
import android.view.Surface
import androidx.annotation.RequiresApi
import com.raw.camera.hdr.HDRProfile
import com.raw.camera.hdr.HDRProfileManager
import kotlinx.coroutines.*
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class HDRCaptureController(
    private val cameraDevice: CameraDevice,
    private val cameraManager: CameraManager,
    private val cameraId: String,
    private val hdrProfileManager: HDRProfileManager,
    private val executor: Executor
) {

    private var captureSession: CameraCaptureSession? = null
    private val hdrOutputConfigs = mutableListOf<OutputConfiguration>()

    suspend fun setupHDRCaptureSession(
        previewSurface: Surface,
        encoderSurface: Surface
    ): Boolean = withContext(Dispatchers.Default) {
        try {
            val hdrProfile = hdrProfileManager.getProfile()

            // Create output configurations
            val previewConfig = OutputConfiguration(previewSurface)
            val encoderConfig = OutputConfiguration(encoderSurface)

            // Set HDR profile if not SDR
            if (hdrProfile != HDRProfile.SDR) {
                setHDRProfile(previewConfig, hdrProfile)
                setHDRProfile(encoderConfig, hdrProfile)
            }

            hdrOutputConfigs.clear()
            hdrOutputConfigs.add(previewConfig)
            hdrOutputConfigs.add(encoderConfig)

            // Create capture session using SessionConfiguration for cleaner API usage on new Android versions
            suspendCoroutine<Boolean> { cont ->
                val stateCallback = object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        captureSession = session
                        if (cont.context.isActive) cont.resume(true)
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {
                        if (cont.context.isActive) cont.resume(false)
                    }
                }

                val sessionConfig = SessionConfiguration(
                    SessionConfiguration.SESSION_REGULAR,
                    hdrOutputConfigs,
                    executor,
                    stateCallback
                )
                
                try {
                    cameraDevice.createCaptureSession(sessionConfig)
                } catch (e: Exception) {
                    if (cont.context.isActive) cont.resume(false)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun setHDRProfile(
        outputConfig: OutputConfiguration,
        profile: HDRProfile
    ) {
        try {
            val dynamicRange = when (profile) {
                HDRProfile.HLG10 -> DynamicRangeProfiles.HLG10
                HDRProfile.HDR10 -> DynamicRangeProfiles.HDR10
                HDRProfile.HDR10PLUS -> DynamicRangeProfiles.HDR10_PLUS
                HDRProfile.DOLBY_VISION -> DynamicRangeProfiles.DOLBY_VISION_10B_HDR_OEM // Assuming Dolby Vision 10b
                else -> return
            }
            outputConfig.setDynamicRangeProfile(dynamicRange)
        } catch (e: Exception) {
            // Fallback silently if profile not supported (should be checked by Detector previously)
        }
    }

    suspend fun startHDRPreview(
        previewRequest: CaptureRequest.Builder
    ): Boolean = withContext(Dispatchers.Default) {
        try {
            val session = captureSession ?: return@withContext false
            previewRequest.setTag("hdr_preview")
            
            session.setRepeatingRequest(
                previewRequest.build(),
                null,
                null // Handler can be null if listener is null
            )
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getHDRProfile(): HDRProfile = hdrProfileManager.getProfile()

    fun switchHDRProfile(profile: HDRProfile) {
        hdrProfileManager.setProfile(profile)
        // Note: Session needs to be recreated after this call by the caller
    }

    fun release() {
        try {
            captureSession?.close()
        } catch (e: Exception) {
            // Ignore close errors
        }
        captureSession = null
        hdrOutputConfigs.clear()
    }
}
