package com.raw.camera.capture

import android.graphics.ImageFormat
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.util.Log
import android.view.Surface
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue

class ImageReaderHandler(
    width: Int,
    height: Int,
    format: Int = ImageFormat.JPEG, // Changed default to JPEG for universal compatibility in Phase 1 tests
    maxImages: Int = 8
) {
    private val imageReader: ImageReader = ImageReader.newInstance(width, height, format, maxImages)
    val surface: Surface = imageReader.surface

    private val imageQueue = ConcurrentLinkedQueue<RawFrameData>()
    val frameMetadataMap = ConcurrentHashMap<Long, CaptureMetadata>()
    private var externalListener: ((RawFrameData) -> Unit)? = null

    data class CaptureMetadata(
        val iso: Int,
        val exposureTime: Long,         // in nanoseconds
        val colorTemperature: Int,      // Kelvin
        val focusDistance: Float,       // diopters
        val blackLevel: Int,            // sensor black point
        val whiteLevel: Int,            // sensor white point
        val bayerPattern: Int,          // CFA pattern code
        val timestamp: Long             // hardware timestamp
    )

    data class RawFrameData(
        val image: Image,
        val timestamp: Long,
        val metadata: CaptureMetadata,
        val sensorIndex: Int = 0,
        val bufferPtr: ByteArray? = null  // Optional pre-allocated buffer
    )

    fun setOnImageAvailableListener(backgroundHandler: Handler) {
        imageReader.setOnImageAvailableListener({ reader ->
            try {
                val image = reader.acquireLatestImage()
                if (image != null) {
                    val timestamp = image.timestamp
                    val metadata = frameMetadataMap[timestamp] ?: defaultMetadata(timestamp)
                    
                    val frameData = RawFrameData(
                        image = image,
                        timestamp = timestamp,
                        metadata = metadata
                    )
                    
                    // Add to queue (optional if listener is set, but keep for robustness)
                    imageQueue.offer(frameData)
                    externalListener?.invoke(frameData)
                    
                    // Metadata cleanup to prevent leaks
                    frameMetadataMap.remove(timestamp)
                    cleanupOldMetadata()
                    
                    Log.v(TAG, "Frame acquired: $timestamp ISO=${metadata.iso}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error acquiring image", e)
            }
        }, backgroundHandler)
    }

    fun storeMetadata(timestamp: Long, metadata: CaptureMetadata) {
        frameMetadataMap[timestamp] = metadata
    }
    
    fun setFrameListener(listener: (RawFrameData) -> Unit) {
        this.externalListener = listener
    }

    // surface property defined above is accessible via .surface syntax

    fun start() {
        // Prepare resources if needed
    }

    fun close() {
        try {
            imageReader.close()
            imageQueue.clear()
            frameMetadataMap.clear()
        } catch (e: Exception) {
             Log.e(TAG, "Error closing ImageReader", e)
        }
    }
    
    private fun defaultMetadata(timestamp: Long): CaptureMetadata {
        return CaptureMetadata(
            iso = 100,
            exposureTime = 33_333_333L,
            colorTemperature = 6500,
            focusDistance = 0f,
            blackLevel = 0,
            whiteLevel = 1023,
            bayerPattern = 0,
            timestamp = timestamp
        )
    }
    
    private fun cleanupOldMetadata() {
        if (frameMetadataMap.size > 100) {
            // Remove oldest entries using simpler iteration for ConcurrentHashMap
            val keys = frameMetadataMap.keys()
            if (keys.hasMoreElements()) {
                 frameMetadataMap.remove(keys.nextElement())
            }
        }
    }

    companion object {
        private const val TAG = "ImageReaderHandler"
    }
}