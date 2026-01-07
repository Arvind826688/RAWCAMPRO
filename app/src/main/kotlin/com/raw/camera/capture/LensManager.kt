package com.raw.camera.capture

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager

enum class LensType {
    ULTRA_WIDE,
    WIDE,
    TELEPHOTO,
    UNKNOWN
}

data class LensInfo(
    val id: String,
    val focalLength: Float,
    val aperture: Float,
    val type: LensType,
    val isLogical: Boolean
)

class LensManager(private val context: Context) {

    private val cameraManager by lazy {
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    }

    private val availableLenses = mutableListOf<LensInfo>()

    fun discoverLenses(): List<LensInfo> {
        availableLenses.clear()
        
        try {
            val cameraIds = cameraManager.cameraIdList
            
            for (id in cameraIds) {
                val chars = cameraManager.getCameraCharacteristics(id)
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                
                // Only interested in BACK cameras for main capture
                if (facing == CameraCharacteristics.LENS_FACING_BACK) {
                    val focalLengths = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                    val apertures = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
                    
                    val focalLength = focalLengths?.get(0) ?: 0f
                    val aperture = apertures?.get(0) ?: 0f
                    
                    // Heuristic for lens type based on focal length (35mm equiv would be better, but actual FL is what we get)
                    // Typical smartphone: UW < 3mm, W ~6mm, Tele > 9mm (Approximation, sensor size matters)
                    // Better approach: Calculate FOV if sensor size known.
                    // Simple bucket for now:
                    
                    val type = when {
                         focalLength < 4.0f -> LensType.ULTRA_WIDE
                         focalLength > 8.0f -> LensType.TELEPHOTO
                         else -> LensType.WIDE
                    }
                    
                    // Check capabilities for Logical Multi-Camera
                    val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
                    val isLogical = caps?.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA) == true
                    
                    availableLenses.add(LensInfo(id, focalLength, aperture, type, isLogical))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        // Sort by focal length
        availableLenses.sortBy { it.focalLength }
        return availableLenses
    }
}
