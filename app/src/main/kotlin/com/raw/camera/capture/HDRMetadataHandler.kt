package com.raw.camera.capture

import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.CaptureResult
import com.raw.camera.hdr.HDRProfile

class HDRMetadataHandler {

    fun applyHDRMetadata(
        requestBuilder: CaptureRequest.Builder,
        profile: HDRProfile
    ) {
        when (profile) {
            HDRProfile.HLG10 -> {
                // HLG generally behaves like standard gamma for exposure, but we can hint preference
                // Standard Auto Exposure is usually fine, but tone mapping might need adjustment if manual
                requestBuilder.set(
                    CaptureRequest.CONTROL_MODE,
                    CameraMetadata.CONTROL_MODE_AUTO
                )
            }
            HDRProfile.HDR10 -> {
                // HDR10 (PQ) is absolute luminance.
                // Auto exposure might target different mid-gray.
                requestBuilder.set(
                    CaptureRequest.CONTROL_MODE,
                    CameraMetadata.CONTROL_MODE_AUTO
                )
            }
            else -> {
                // SDR default
                requestBuilder.set(
                    CaptureRequest.CONTROL_MODE,
                    CameraMetadata.CONTROL_MODE_AUTO
                )
                // Ensure standard tone map mode
                requestBuilder.set(
                    CaptureRequest.TONEMAP_MODE,
                    CameraMetadata.TONEMAP_MODE_FAST
                )
            }
        }
    }

    fun extractHDRMetadata(result: CaptureResult): Map<String, Any> {
        val metadata = mutableMapOf<String, Any>()
        
        result.get(CaptureResult.SENSOR_EXPOSURE_TIME)?.let { 
            metadata["exposureTime"] = it 
        }
        result.get(CaptureResult.SENSOR_SENSITIVITY)?.let { 
            metadata["iso"] = it 
        }
        result.get(CaptureResult.LENS_FOCUS_DISTANCE)?.let { 
            metadata["focusDistance"] = it 
        }
        result.get(CaptureResult.CONTROL_AWB_MODE)?.let {
            metadata["awbMode"] = it
        }
        
        return metadata
    }
}
