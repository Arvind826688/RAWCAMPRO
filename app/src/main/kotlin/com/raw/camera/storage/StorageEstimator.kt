package com.raw.camera.storage

import java.io.File

class StorageEstimator {

    /**
     * Calculates estimated remaining recording time in seconds.
     * @param bitrateBytesPerSec Total system bitrate (Video + Audio + Metadata)
     * @param storageRoot Target directory
     */
    fun calculateRemainingSeconds(bitrateBytesPerSec: Long, storageRoot: File): Long {
        if (bitrateBytesPerSec <= 0) return 3600 * 99 // "Info"
        
        val usableSpace = storageRoot.usableSpace // bytes
        
        // Safety buffer: keep 500MB free
        val safeSpace = usableSpace - (500 * 1024 * 1024)
        
        if (safeSpace <= 0) return 0
        
        return safeSpace / bitrateBytesPerSec
    }
    
    /**
     * Returns a "Quality Traffic Light" status based on write speed capability vs bitrate.
     * @param measuredWriteSpeedBytesPerSec From benchmark
     * @param targetBitrateBytesPerSec Setup bitrate
     */
    fun getQualityStatus(measuredWriteSpeedBytesPerSec: Long, targetBitrateBytesPerSec: Long): QualityStatus {
        val margin = measuredWriteSpeedBytesPerSec - targetBitrateBytesPerSec
        return when {
            margin > (targetBitrateBytesPerSec * 0.5) -> QualityStatus.GREEN // >1.5x headroom
            margin > 0 -> QualityStatus.YELLOW // Fits, but tight
            else -> QualityStatus.RED // Dropped frames imminent
        }
    }
    
    enum class QualityStatus { GREEN, YELLOW, RED }
}
