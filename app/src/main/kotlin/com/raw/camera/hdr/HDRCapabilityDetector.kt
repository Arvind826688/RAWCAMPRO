package com.raw.camera.hdr

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.params.DynamicRangeProfiles
import android.os.Build
import androidx.annotation.RequiresApi

data class HDRCapabilities(
    val isHDRSupported: Boolean,
    val supportedProfiles: List<String>,
    val preferredProfile: String?,
    val displayHasHDR: Boolean,
    val minSdkVersion: Int,
    val deviceSensorBits: Int
)

class HDRCapabilityDetector(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    fun detectHDRCapabilities(cameraId: String): HDRCapabilities {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            detectHDRCapabilitiesAndroid13Plus(cameraId)
        } else {
            // Fallback to SDR only on older Android versions
            HDRCapabilities(
                isHDRSupported = false,
                supportedProfiles = emptyList(),
                preferredProfile = null,
                displayHasHDR = false,
                minSdkVersion = Build.VERSION.SDK_INT,
                deviceSensorBits = 8
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun detectHDRCapabilitiesAndroid13Plus(cameraId: String): HDRCapabilities {
        val characteristics = cameraManager.getCameraCharacteristics(cameraId)

        // Check for 10-bit support (required for HDR)
        val supportedProfiles = characteristics.get(
            CameraCharacteristics.REQUEST_AVAILABLE_DYNAMIC_RANGE_PROFILES
        )

        if (supportedProfiles == null) {
            return HDRCapabilities(
                isHDRSupported = false,
                supportedProfiles = emptyList(),
                preferredProfile = null,
                displayHasHDR = detectDisplayHDR(),
                minSdkVersion = Build.VERSION.SDK_INT,
                deviceSensorBits = 8
            )
        }

        val availableProfiles = supportedProfiles.supportedProfiles
        val profileNames = mutableListOf<String>()
        var preferredProfile: String? = null

        // Check for specific HDR profiles (in order of preference)
        if (availableProfiles.contains(DynamicRangeProfiles.HLG10)) {
            profileNames.add("HLG10")
            preferredProfile = "HLG10" // HLG is often preferred for broadcast/reliability
        }
        if (availableProfiles.contains(DynamicRangeProfiles.HDR10)) {
            profileNames.add("HDR10")
            if (preferredProfile == null) preferredProfile = "HDR10"
        }
        if (availableProfiles.contains(DynamicRangeProfiles.HDR10_PLUS)) {
            profileNames.add("HDR10+")
        }
        if (availableProfiles.contains(DynamicRangeProfiles.DOLBY_VISION_10B_HDR_OEM)) {
            profileNames.add("DOLBY_VISION")
        }

        // Get sensor bit depth
        val sensorBits = getSensorBitDepth(characteristics)

        return HDRCapabilities(
            isHDRSupported = profileNames.isNotEmpty(),
            supportedProfiles = profileNames,
            preferredProfile = preferredProfile,
            displayHasHDR = detectDisplayHDR(),
            minSdkVersion = Build.VERSION.SDK_INT,
            deviceSensorBits = sensorBits
        )
    }

    private fun getSensorBitDepth(characteristics: CameraCharacteristics): Int {
        // This is a heuristic as Android doesn't always expose exact bit depth directly
        // But if dynamic range profiles are present (checked above), it likely supports 10-bit.
        // For accurate RAW depth, SENSOR_INFO_WHITE_LEVEL could be a hint, but active array isn't direct.
        // We will assume 10-bit if HDR is supported via DynamicRangeProfiles.
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
             val profiles = characteristics.get(CameraCharacteristics.REQUEST_AVAILABLE_DYNAMIC_RANGE_PROFILES)
             if (profiles != null && profiles.supportedProfiles.isNotEmpty()) 10 else 8
        } else {
             8
        }
    }

    private fun detectDisplayHDR(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                // In an Activity context we could use window.decorView.display
                // Here we try context.display if available (Android 11+ for Context.getDisplay())
                // Or fallback to DisplayManager
                val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as android.hardware.display.DisplayManager
                val display = displayManager.getDisplay(android.view.Display.DEFAULT_DISPLAY)
                
                val hdrCapabilities = display?.hdrCapabilities
                hdrCapabilities?.supportedHdrTypes?.isNotEmpty() == true
            } catch (e: Exception) {
                false
            }
        } else {
            false
        }
    }
}
