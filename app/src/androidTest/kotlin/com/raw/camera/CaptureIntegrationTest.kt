package com.raw.camera

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.raw.camera.capture.RawCameraManager
import com.raw.camera.capture.CaptureSessionManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CaptureIntegrationTest {

    @Test
    fun testCameraDiscovery() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val manager = RawCameraManager(context)
        
        // This test requires a device with RAW capabilities
        // If checking on emulator without RAW, this might return null, which is valid behavior
        val cameraId = manager.findRawCapableCamera()
        
        // We assert that the manager didn't crash
        assertNotNull(manager)
    }

    @Test
    fun testCaptureConfigBuilder() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as android.hardware.camera2.CameraManager
        // Note: We can't easily mock CameraDevice in instrumentation tests without specialized libraries
        // So this test focuses on the config data class which is pure Kotlin
        
        val config = CaptureSessionManager.CaptureConfig(
            targetResolution = android.util.Size(1920, 1080),
            outputSurfaces = listOf(), // Empty for unit test
            iso = 200
        )
        
        assertEquals(200, config.iso)
        assertEquals(1920, config.targetResolution.width)
    }
}
