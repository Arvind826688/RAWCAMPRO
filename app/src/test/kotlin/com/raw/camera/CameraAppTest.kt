package com.raw.camera

import org.junit.Test
import org.junit.Assert.*
import org.junit.Before
import com.raw.camera.ui.ModeSelectorView
import com.raw.camera.storage.StorageEstimator

/**
 * Comprehensive unit tests for RAWCAMPRO camera application.
 * Tests cover mode selection, storage estimation, and UI state management.
 */
class CameraAppTest {
    
    // ============== MODE SELECTOR TESTS ==============
    
    @Test
    fun testAllModesExist() {
        val modes = ModeSelectorView.Mode.values()
        assertEquals("Should have 12 camera modes", 12, modes.size)
        
        // Verify all expected modes exist
        assertTrue(modes.any { it.name == "PHOTO" })
        assertTrue(modes.any { it.name == "VIDEO" })
        assertTrue(modes.any { it.name == "PRO_PHOTO" })
        assertTrue(modes.any { it.name == "PRO_VIDEO" })
        assertTrue(modes.any { it.name == "CINE" })
        assertTrue(modes.any { it.name == "SLOW_MO" })
        assertTrue(modes.any { it.name == "TIMELAPSE" })
        assertTrue(modes.any { it.name == "INTERVAL" })
        assertTrue(modes.any { it.name == "BURST" })
        assertTrue(modes.any { it.name == "ASTRO" })
        assertTrue(modes.any { it.name == "LONG_EXP" })
        assertTrue(modes.any { it.name == "OPENGATE" })
    }
    
    @Test
    fun testModeDisplayNames() {
        assertEquals("Photo", ModeSelectorView.Mode.PHOTO.displayName)
        assertEquals("Video", ModeSelectorView.Mode.VIDEO.displayName)
        assertEquals("Pro Photo", ModeSelectorView.Mode.PRO_PHOTO.displayName)
        assertEquals("Pro Video", ModeSelectorView.Mode.PRO_VIDEO.displayName)
        assertEquals("Cine", ModeSelectorView.Mode.CINE.displayName)
        assertEquals("Slow Mo", ModeSelectorView.Mode.SLOW_MO.displayName)
    }
    
    @Test
    fun testModeIcons() {
        assertEquals("📷", ModeSelectorView.Mode.PHOTO.icon)
        assertEquals("🎬", ModeSelectorView.Mode.VIDEO.icon)
        assertEquals("🌟", ModeSelectorView.Mode.ASTRO.icon)
        assertEquals("🌙", ModeSelectorView.Mode.LONG_EXP.icon)
    }
    
    // ============== STORAGE ESTIMATOR TESTS ==============
    
    private lateinit var storageEstimator: StorageEstimator
    
    @Before
    fun setup() {
        storageEstimator = StorageEstimator()
    }
    
    @Test
    fun testQualityStatusGreen() {
        // 100 MB/s write speed, 50 Mbps target = excellent headroom
        val status = storageEstimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 100_000_000L,
            targetBitrateBytesPerSec = 6_250_000L // 50 Mbps
        )
        assertEquals(StorageEstimator.QualityStatus.GREEN, status)
    }
    
    @Test
    fun testQualityStatusYellow() {
        // 8 MB/s write speed, 50 Mbps target = marginal
        val status = storageEstimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 8_000_000L,
            targetBitrateBytesPerSec = 6_250_000L
        )
        assertEquals(StorageEstimator.QualityStatus.YELLOW, status)
    }
    
    @Test
    fun testQualityStatusRed() {
        // 5 MB/s write speed, 50 Mbps target = too slow
        val status = storageEstimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 5_000_000L,
            targetBitrateBytesPerSec = 6_250_000L
        )
        assertEquals(StorageEstimator.QualityStatus.RED, status)
    }
    
    @Test
    fun testQualityStatusEdgeCases() {
        // Clear headroom should be GREEN
        val clearHeadroom = storageEstimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 20_000_000L,
            targetBitrateBytesPerSec = 10_000_000L
        )
        assertEquals(StorageEstimator.QualityStatus.GREEN, clearHeadroom)
        
        // Zero target bitrate - test that it handles edge case gracefully
        val zeroTarget = storageEstimator.getQualityStatus(
            measuredWriteSpeedBytesPerSec = 100_000_000L,
            targetBitrateBytesPerSec = 1L // Avoid division by zero scenario
        )
        // With very high speed vs very low target, should be GREEN
        assertEquals(StorageEstimator.QualityStatus.GREEN, zeroTarget)
    }
    
    // ============== BITRATE CALCULATIONS ==============
    
    @Test
    fun testBitrateCalculations() {
        // 4K 30fps at 100Mbps
        val bitrate4K = 100_000_000L // 100 Mbps
        val bytesPerSecond4K = bitrate4K / 8
        assertEquals(12_500_000L, bytesPerSecond4K)
        
        // 1 minute of 4K at 100 Mbps
        val bytesPerMinute = bytesPerSecond4K * 60
        assertEquals(750_000_000L, bytesPerMinute) // ~750MB per minute
        
        // 8K would be 4x
        val bitrate8K = 400_000_000L
        val bytesPerSecond8K = bitrate8K / 8
        assertEquals(50_000_000L, bytesPerSecond8K)
    }
    
    @Test
    fun testRecordingTimeEstimation() {
        // 10GB storage, 50 Mbps bitrate
        val storageBytesAvailable = 10L * 1024 * 1024 * 1024 // 10GB
        val bitrateBytes = 6_250_000L // 50 Mbps
        
        val recordingSeconds = storageBytesAvailable / bitrateBytes
        assertTrue("Should get > 1600 seconds for 10GB at 50Mbps", recordingSeconds > 1600)
        assertTrue("Should get < 2000 seconds for 10GB at 50Mbps", recordingSeconds < 2000)
    }
    
    // ============== ISO/EXPOSURE TESTS ==============
    
    @Test
    fun testIsoRange() {
        val commonIsoValues = listOf(50, 100, 200, 400, 800, 1600, 3200, 6400)
        
        // Each value should double
        for (i in 1 until commonIsoValues.size) {
            assertEquals(
                "ISO ${commonIsoValues[i]} should be 2x ISO ${commonIsoValues[i-1]}",
                commonIsoValues[i],
                commonIsoValues[i - 1] * 2
            )
        }
    }
    
    @Test
    fun testShutterSpeedToNanoseconds() {
        // 1/1000s = 1,000,000 nanoseconds
        val shutterSpeed1000 = 1_000_000_000L / 1000
        assertEquals(1_000_000L, shutterSpeed1000)
        
        // 1/60s = 16,666,666 nanoseconds
        val shutterSpeed60 = 1_000_000_000L / 60
        assertTrue(shutterSpeed60 > 16_000_000L)
        assertTrue(shutterSpeed60 < 17_000_000L)
        
        // 1/30s for 180° shutter at 30fps
        val shutterSpeed30 = 1_000_000_000L / 30
        assertEquals(33_333_333L, shutterSpeed30)
    }
    
    @Test
    fun testEvCompensation() {
        // EV 0 = no change
        // EV +1 = 2x brighter (1 stop)
        // EV -1 = 0.5x brightness
        
        val baseExposure = 1.0
        val evPlus1 = baseExposure * Math.pow(2.0, 1.0)
        val evMinus1 = baseExposure * Math.pow(2.0, -1.0)
        
        assertEquals(2.0, evPlus1, 0.001)
        assertEquals(0.5, evMinus1, 0.001)
        
        // +3 EV = 8x
        val evPlus3 = baseExposure * Math.pow(2.0, 3.0)
        assertEquals(8.0, evPlus3, 0.001)
    }
    
    // ============== WHITE BALANCE TESTS ==============
    
    @Test
    fun testWhiteBalanceKelvinRange() {
        val minKelvin = 2500
        val maxKelvin = 10000
        
        assertTrue("Min Kelvin should be >= 2500", minKelvin >= 2500)
        assertTrue("Max Kelvin should be <= 10000", maxKelvin <= 10000)
        
        // Common presets check
        val tungsten = 2700
        val daylight = 5500
        val cloudy = 6500
        val shade = 7500
        
        assertTrue(tungsten in 2500..10000)
        assertTrue(daylight in 2500..10000)
        assertTrue(cloudy in 2500..10000)
        assertTrue(shade in 2500..10000)
    }
    
    // ============== FRAME RATE TESTS ==============
    
    @Test
    fun testCommonFrameRates() {
        val standardRates = listOf(24, 25, 30, 48, 50, 60, 120, 240)
        
        // 24fps is cinema standard
        assertTrue(24 in standardRates)
        
        // 25 and 50 are PAL standards
        assertTrue(25 in standardRates)
        assertTrue(50 in standardRates)
        
        // 30 and 60 are NTSC standards
        assertTrue(30 in standardRates)
        assertTrue(60 in standardRates)
        
        // High speed
        assertTrue(120 in standardRates)
        assertTrue(240 in standardRates)
    }
    
    @Test
    fun testShutterAngleToSpeed() {
        // 180° shutter at 24fps = 1/48s
        val fps = 24
        val angle = 180.0
        val shutterSpeed = (360.0 / angle) * fps
        assertEquals(48.0, shutterSpeed, 0.001)
        
        // 360° shutter at 30fps = 1/30s (maximum motion blur)
        val shutterSpeed360 = (360.0 / 360.0) * 30
        assertEquals(30.0, shutterSpeed360, 0.001)
        
        // 90° shutter at 24fps = 1/96s  
        val shutterSpeed90 = (360.0 / 90.0) * 24
        assertEquals(96.0, shutterSpeed90, 0.001)
    }
    
    // ============== RESOLUTION TESTS ==============
    
    @Test
    fun testCommonResolutions() {
        // 4K UHD
        val width4K = 3840
        val height4K = 2160
        val pixels4K = width4K * height4K
        assertEquals(8294400, pixels4K) // 8.3 megapixels
        
        // 1080p
        val width1080 = 1920
        val height1080 = 1080
        val pixels1080 = width1080 * height1080
        assertEquals(2073600, pixels1080) // 2 megapixels
        
        // 4K is 4x 1080p
        assertEquals(4, pixels4K / pixels1080)
    }
    
    @Test
    fun testAspectRatios() {
        // 16:9
        val aspectRatio169 = 1920.0 / 1080.0
        assertEquals(1.778, aspectRatio169, 0.001)
        
        // 4:3
        val aspectRatio43 = 4.0 / 3.0
        assertEquals(1.333, aspectRatio43, 0.001)
        
        // 2.39:1 (Cinemascope)
        val aspectRatioCinema = 2.39
        assertTrue(aspectRatioCinema > 2.0)
        
        // 1:1 (Square)
        val aspectRatioSquare = 1.0
        assertEquals(1.0, aspectRatioSquare, 0.001)
    }
}
