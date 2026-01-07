package com.raw.camera

import org.junit.Test
import org.junit.Assert.*
import com.raw.camera.storage.StorageEstimator
import java.io.File

class RawCameraTest {
    
    @Test
    fun testBasicMath() {
        assertEquals(4, 2 + 2)
    }
    
    @Test
    fun testStorageEstimatorQualityStatus() {
        val estimator = StorageEstimator()
        
        // Test with high write speed (should be GREEN)
        val greenStatus = estimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 100_000_000L, // 100 MB/s
            targetBitrateBytesPerSec = 6_250_000L // 50 Mbps
        )
        assertEquals(StorageEstimator.QualityStatus.GREEN, greenStatus)
        
        // Test with marginal speed (should be YELLOW)
        val yellowStatus = estimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 8_000_000L, // 8 MB/s
            targetBitrateBytesPerSec = 6_250_000L // 50 Mbps
        )
        assertEquals(StorageEstimator.QualityStatus.YELLOW, yellowStatus)
        
        // Test with too slow speed (should be RED)
        val redStatus = estimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 5_000_000L, // 5 MB/s
            targetBitrateBytesPerSec = 6_250_000L // 50 Mbps
        )
        assertEquals(StorageEstimator.QualityStatus.RED, redStatus)
    }
    
    @Test
    fun testQualityStatusBoundaries() {
        val estimator = StorageEstimator()
        
        // Exact 1.5x headroom boundary test
        val boundaryStatus = estimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 10_000_001L,
            targetBitrateBytesPerSec = 6_666_666L // Just over 1.5x
        )
        assertEquals(StorageEstimator.QualityStatus.GREEN, boundaryStatus)
    }
}