package com.raw.camera.features

import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Manages Timelapse Recording (Intervalometer).
 * Triggers a "Frame Capture" event every [intervalSec].
 */
class TimelapseController(
    private val onCaptureFrame: () -> Unit
) {
    private var job: Job? = null
    private var intervalMs: Long = 1000

    fun setInterval(seconds: Double) {
        intervalMs = (seconds * 1000).toLong()
    }

    fun start(scope: CoroutineScope) {
        stop()
        job = scope.launch(Dispatchers.Main) {
            while (isActive) {
                // Trigger Capture
                onCaptureFrame()
                
                // Wait interval
                delay(intervalMs)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    fun isRunning(): Boolean = job?.isActive == true
}
