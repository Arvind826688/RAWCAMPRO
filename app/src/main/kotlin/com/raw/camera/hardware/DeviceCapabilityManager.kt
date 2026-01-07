package com.raw.camera.hardware

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.params.StreamConfigurationMap
import android.os.Build
import android.util.Log
import android.util.Range
import android.util.Size

/**
 * Comprehensive hardware capability detection to maximize camera performance.
 * Detects all available features and provides them for settings menus.
 */
class DeviceCapabilityManager(private val context: Context) {

    private val cameraManager by lazy { context.getSystemService(Context.CAMERA_SERVICE) as CameraManager }
    
    companion object {
        private const val TAG = "DeviceCapabilityManager"
    }

    // ============== DATA CLASSES ==============
    
    data class LensInfo(
        val id: String,
        val facing: Int,
        val focalLength: Float,
        val isLogical: Boolean,
        val physicalIds: Set<String> = emptySet(),
        val name: String = ""
    )
    
    data class CameraCapabilities(
        val cameraId: String,
        val supportsRaw: Boolean,
        val supports10Bit: Boolean,
        val supportsManualSensor: Boolean,
        val supportsManualPostProcessing: Boolean,
        val supportsBurstCapture: Boolean,
        val supportsReadSensorSettings: Boolean,
        
        // Resolutions
        val photoResolutions: List<Size>,
        val videoResolutions: List<Size>,
        val rawResolutions: List<Size>,
        
        // Frame rates
        val supportedFrameRates: List<Int>,
        val maxFrameRate: Int,
        val supportsHighSpeed: Boolean,
        val highSpeedResolutions: List<Size>,
        
        // HDR
        val hdrModes: List<String>,
        
        // ISO
        val isoRange: Range<Int>?,
        
        // Exposure
        val exposureRange: Range<Long>?,  // nanoseconds
        val exposureCompensationRange: Range<Int>?,
        val exposureCompensationStep: Float,
        
        // Focus
        val focusModes: List<Int>,
        val minFocusDistance: Float,  // diopters (0 = infinity)
        val hyperfocalDistance: Float,
        
        // Stabilization
        val supportsOis: Boolean,
        val supportsEis: Boolean,
        val videoStabilizationModes: List<Int>,
        
        // Flash
        val hasFlash: Boolean,
        val flashModes: List<Int>,
        
        // Face & Scene Detection
        val faceDetectModes: List<Int>,
        val maxFaceCount: Int,
        val sceneModesAvailable: List<Int>,
        
        // White Balance
        val awbModes: List<Int>,
        
        // Effects
        val effectModes: List<Int>,
        
        // Sensor
        val sensorSize: android.util.SizeF?,
        val pixelArraySize: Size?,
        val activeArraySize: android.graphics.Rect?,
        val maxDigitalZoom: Float,
        val timestamp: String
    )

    // ============== CAPABILITY DETECTION ==============
    
    /**
     * Detects ALL capabilities of a camera - the core of maximizing hardware potential.
     */
    fun getFullCapabilities(cameraId: String): CameraCapabilities? {
        return try {
            val chars = cameraManager.getCameraCharacteristics(cameraId)
            val capabilities = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: intArrayOf()
            val configMap = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            
            CameraCapabilities(
                cameraId = cameraId,
                supportsRaw = capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_RAW),
                supports10Bit = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_DYNAMIC_RANGE_TEN_BIT)
                } else false,
                supportsManualSensor = capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR),
                supportsManualPostProcessing = capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_POST_PROCESSING),
                supportsBurstCapture = capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_BURST_CAPTURE),
                supportsReadSensorSettings = capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_READ_SENSOR_SETTINGS),
                
                // Resolutions
                photoResolutions = getResolutions(configMap, ImageFormat.JPEG),
                videoResolutions = getVideoResolutions(configMap),
                rawResolutions = if (capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_RAW)) {
                    getResolutions(configMap, ImageFormat.RAW_SENSOR)
                } else emptyList(),
                
                // Frame rates
                supportedFrameRates = getSupportedFrameRates(chars),
                maxFrameRate = getMaxFrameRate(chars),
                supportsHighSpeed = capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_CONSTRAINED_HIGH_SPEED_VIDEO),
                highSpeedResolutions = getHighSpeedResolutions(configMap),
                
                // HDR
                hdrModes = getHdrModes(chars),
                
                // ISO
                isoRange = chars.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE),
                
                // Exposure
                exposureRange = chars.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE),
                exposureCompensationRange = chars.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE),
                exposureCompensationStep = chars.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_STEP)?.toFloat() ?: 0f,
                
                // Focus
                focusModes = chars.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES)?.toList() ?: emptyList(),
                minFocusDistance = chars.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE) ?: 0f,
                hyperfocalDistance = chars.get(CameraCharacteristics.LENS_INFO_HYPERFOCAL_DISTANCE) ?: 0f,
                
                // Stabilization 
                supportsOis = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION)?.contains(1) == true,
                supportsEis = chars.get(CameraCharacteristics.CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES)?.contains(
                    CameraMetadata.CONTROL_VIDEO_STABILIZATION_MODE_ON
                ) == true,
                videoStabilizationModes = chars.get(CameraCharacteristics.CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES)?.toList() ?: emptyList(),
                
                // Flash
                hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true,
                flashModes = chars.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_MODES)?.toList() ?: emptyList(),
                
                // Face Detection
                faceDetectModes = chars.get(CameraCharacteristics.STATISTICS_INFO_AVAILABLE_FACE_DETECT_MODES)?.toList() ?: emptyList(),
                maxFaceCount = chars.get(CameraCharacteristics.STATISTICS_INFO_MAX_FACE_COUNT) ?: 0,
                sceneModesAvailable = chars.get(CameraCharacteristics.CONTROL_AVAILABLE_SCENE_MODES)?.toList() ?: emptyList(),
                
                // White Balance
                awbModes = chars.get(CameraCharacteristics.CONTROL_AWB_AVAILABLE_MODES)?.toList() ?: emptyList(),
                
                // Effects
                effectModes = chars.get(CameraCharacteristics.CONTROL_AVAILABLE_EFFECTS)?.toList() ?: emptyList(),
                
                // Sensor info
                sensorSize = chars.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE),
                pixelArraySize = chars.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE),
                activeArraySize = chars.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE),
                maxDigitalZoom = chars.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM) ?: 1f,
                timestamp = System.currentTimeMillis().toString()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting capabilities for $cameraId", e)
            null
        }
    }
    
    private fun getResolutions(configMap: StreamConfigurationMap?, format: Int): List<Size> {
        return try {
            configMap?.getOutputSizes(format)?.sortedByDescending { it.width * it.height } ?: emptyList()
        } catch (e: Exception) { emptyList() }
    }
    
    private fun getVideoResolutions(configMap: StreamConfigurationMap?): List<Size> {
        return try {
            configMap?.getOutputSizes(android.media.MediaRecorder::class.java)
                ?.sortedByDescending { it.width * it.height } ?: emptyList()
        } catch (e: Exception) { emptyList() }
    }
    
    private fun getHighSpeedResolutions(configMap: StreamConfigurationMap?): List<Size> {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                configMap?.highSpeedVideoSizes?.toList() ?: emptyList()
            } else emptyList()
        } catch (e: Exception) { emptyList() }
    }
    
    private fun getSupportedFrameRates(chars: CameraCharacteristics): List<Int> {
        val rates = mutableSetOf<Int>()
        try {
            val fpsRanges = chars.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES)
            fpsRanges?.forEach { range ->
                rates.add(range.upper)
            }
        } catch (e: Exception) { }
        return rates.sorted()
    }
    
    private fun getMaxFrameRate(chars: CameraCharacteristics): Int {
        return try {
            val fpsRanges = chars.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES)
            fpsRanges?.maxOfOrNull { it.upper } ?: 30
        } catch (e: Exception) { 30 }
    }
    
    private fun getHdrModes(chars: CameraCharacteristics): List<String> {
        val modes = mutableListOf<String>()
        try {
            val capabilities = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: intArrayOf()
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_DYNAMIC_RANGE_TEN_BIT)) {
                    modes.add("HDR10")
                    modes.add("HLG")
                }
            }
            
            // Check for HDR scene mode
            val sceneModes = chars.get(CameraCharacteristics.CONTROL_AVAILABLE_SCENE_MODES)
            if (sceneModes?.contains(CameraMetadata.CONTROL_SCENE_MODE_HDR) == true) {
                modes.add("HDR (Scene)")
            }
        } catch (e: Exception) { }
        return modes
    }

    // ============== LEGACY METHODS (kept for compatibility) ==============
    
    fun supportsRaw(cameraId: String): Boolean {
        return getFullCapabilities(cameraId)?.supportsRaw ?: false
    }

    fun supports10Bit(cameraId: String): Boolean {
        return getFullCapabilities(cameraId)?.supports10Bit ?: false
    }

    fun getAvailableLenses(): List<LensInfo> {
        val lenses = mutableListOf<LensInfo>()
        try {
            for (id in cameraManager.cameraIdList) {
                val chars = cameraManager.getCameraCharacteristics(id)
                val facing = chars.get(CameraCharacteristics.LENS_FACING) ?: -1
                val focalLengths = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                val focalLength = focalLengths?.firstOrNull() ?: 0f
                val capabilities = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: intArrayOf()
                val isLogical = capabilities.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA)
                
                val physicalIds = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && isLogical) {
                    chars.physicalCameraIds
                } else emptySet()
                
                // Determine lens name based on focal length and facing
                val name = when {
                    facing == CameraCharacteristics.LENS_FACING_FRONT -> "Front Camera"
                    focalLength < 2.5f -> "Ultra Wide"
                    focalLength < 4.0f -> "Wide"
                    focalLength < 6.0f -> "Standard"
                    else -> "Telephoto"
                }
                
                lenses.add(LensInfo(id, facing, focalLength, isLogical, physicalIds, name))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error enumerating lenses", e)
        }
        return lenses
    }
    
    fun isNeonSupported(): Boolean {
        val abi = Build.CPU_ABI
        return abi.contains("arm64") || abi.contains("v7a")
    }
    
    /**
     * Get recommended settings based on hardware capabilities.
     * Maximizes quality while ensuring stability.
     */
    fun getRecommendedSettings(cameraId: String, storageMBps: Double): RecommendedSettings {
        val caps = getFullCapabilities(cameraId) ?: return RecommendedSettings.DEFAULT
        
        // Find best resolution that storage can handle
        val maxBitrateMbps = (storageMBps * 0.8 * 8).toInt() // 80% of storage speed, converted to Mbps
        
        val recommendedResolution = when {
            maxBitrateMbps >= 200 && caps.videoResolutions.any { it.width >= 3840 } -> 
                caps.videoResolutions.first { it.width >= 3840 }
            maxBitrateMbps >= 50 && caps.videoResolutions.any { it.width >= 1920 } -> 
                caps.videoResolutions.first { it.width >= 1920 }
            else -> caps.videoResolutions.lastOrNull() ?: Size(1280, 720)
        }
        
        val recommendedFps = when {
            maxBitrateMbps >= 100 && caps.maxFrameRate >= 60 -> 60
            caps.maxFrameRate >= 30 -> 30
            else -> caps.maxFrameRate
        }
        
        return RecommendedSettings(
            resolution = recommendedResolution,
            frameRate = recommendedFps,
            bitrateMbps = minOf(maxBitrateMbps, 200),
            useHdr = caps.hdrModes.isNotEmpty() && maxBitrateMbps >= 100,
            useRaw = caps.supportsRaw && maxBitrateMbps >= 150,
            useOis = caps.supportsOis,
            useEis = caps.supportsEis && !caps.supportsOis // Prefer OIS over EIS
        )
    }
    
    data class RecommendedSettings(
        val resolution: Size,
        val frameRate: Int,
        val bitrateMbps: Int,
        val useHdr: Boolean,
        val useRaw: Boolean,
        val useOis: Boolean,
        val useEis: Boolean
    ) {
        companion object {
            val DEFAULT = RecommendedSettings(
                resolution = Size(1920, 1080),
                frameRate = 30,
                bitrateMbps = 50,
                useHdr = false,
                useRaw = false,
                useOis = false,
                useEis = false
            )
        }
    }
}

