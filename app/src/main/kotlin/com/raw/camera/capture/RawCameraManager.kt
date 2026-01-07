package com.raw.camera.capture

import android.content.Context
import android.hardware.camera2.*
import android.hardware.camera2.*
import android.hardware.camera2.CameraMetadata.*
import android.graphics.ImageFormat
import android.util.Log
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class RawCameraManager(private val context: Context) {
    
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    
    data class RawCapabilities(
        val supportsRaw: Boolean,
        val supportsBurst: Boolean,
        val maxRawResolution: android.util.Size,
        val rawFormats: List<Int>,
        val maxFrameRate: Int,
        val isoRange: IntRange,
        val shutterRange: LongRange,
        val sensorBayerPattern: Int,
        val sensorBlackLevel: Int
    )
    
    suspend fun findRawCapableCamera(): String? = suspendCancellableCoroutine { cont ->
        try {
            val cameraIds = cameraManager.cameraIdList
            for (cameraId in cameraIds) {
                val characteristics = cameraManager.getCameraCharacteristics(cameraId)
                val capabilities = characteristics.get(
                    CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES
                ) ?: IntArray(0)
                
                val level = characteristics.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)
                val isProLevel = level == INFO_SUPPORTED_HARDWARE_LEVEL_FULL || 
                                 level == INFO_SUPPORTED_HARDWARE_LEVEL_3

                if (capabilities.contains(REQUEST_AVAILABLE_CAPABILITIES_RAW) && isProLevel) {
                    Log.i(TAG, "Found Pro RAW-capable camera: $cameraId")
                    if (cont.isActive) {
                        cont.resume(cameraId)
                    }
                    return@suspendCancellableCoroutine
                } else if (capabilities.contains(REQUEST_AVAILABLE_CAPABILITIES_RAW)) {
                     Log.w(TAG, "Skipping Limited RAW camera: $cameraId")
                }
            }
            if (cont.isActive) {
                cont.resume(null)
            }
        } catch (e: CameraAccessException) {
            if (cont.isActive) {
                cont.resumeWithException(e)
            }
        }
    }
    
    fun getRawCapabilities(cameraId: String): RawCapabilities {
        val characteristics = cameraManager.getCameraCharacteristics(cameraId)
        val configMap = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
        
        // RAW Formats
        val rawFormats = configMap?.outputFormats?.filter { 
            it == ImageFormat.RAW_SENSOR || it == ImageFormat.RAW10 || it == ImageFormat.RAW12 
        } ?: emptyList()
        
        // Max Resolution (RAW_SENSOR)
        val rawSizes = configMap?.getOutputSizes(ImageFormat.RAW_SENSOR)
        val maxRawSize = rawSizes?.maxByOrNull { it.width * it.height } ?: android.util.Size(0, 0)

        // Burst
        val capabilities = characteristics.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
        val supportsBurst = capabilities?.contains(REQUEST_AVAILABLE_CAPABILITIES_BURST_CAPTURE) == true
        
        // ranges
        val isoRange = characteristics.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
        val shutterRange = characteristics.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
        
        return RawCapabilities(
            supportsRaw = rawFormats.isNotEmpty(),
            supportsBurst = supportsBurst,
            maxRawResolution = maxRawSize,
            rawFormats = rawFormats,
            maxFrameRate = 60, // Simplify for now
            isoRange = (isoRange?.lower ?: 100)..(isoRange?.upper ?: 10000),
            shutterRange = (shutterRange?.lower ?: 10000L)..(shutterRange?.upper ?: 1000000000L),
            sensorBayerPattern = characteristics.get(CameraCharacteristics.SENSOR_INFO_COLOR_FILTER_ARRANGEMENT) ?: SENSOR_INFO_COLOR_FILTER_ARRANGEMENT_RGGB,
            sensorBlackLevel = characteristics.get(CameraCharacteristics.SENSOR_BLACK_LEVEL_PATTERN)?.getOffsetForIndex(0, 0) ?: 0
        )
    }
    
    companion object {
        private const val TAG = "RawCameraManager"
    }
}