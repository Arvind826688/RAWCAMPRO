package com.raw.camera.processing

/**
 * Handles timestamp offsetting for Pause/Resume functionality.
 * When recording is paused, we accumulate "gap" time.
 * When resuming, we subtract that total gap from the monotonic timestamp 
 * of new frames so they appear contiguous in the file.
 */
class TimestampAdjuster {

    private var totalPauseOffsetUs: Long = 0
    private var lastPauseStartUs: Long = 0
    private var isPaused = false

    fun pause(monotonicTimeUs: Long) {
        if (!isPaused) {
            isPaused = true
            lastPauseStartUs = monotonicTimeUs
        }
    }

    fun resume(monotonicTimeUs: Long) {
        if (isPaused) {
            isPaused = false
            // Calculate how long we were paused
            // gap = now - pauseStart
            val gap = monotonicTimeUs - lastPauseStartUs
            totalPauseOffsetUs += gap
        }
    }

    fun adjustPts(monotonicTimeUs: Long): Long {
        if (isPaused) {
            // If we receive frames while paused, we usually drop them or return -1
            return -1L 
        }
        return monotonicTimeUs - totalPauseOffsetUs
    }
    
    fun reset() {
        totalPauseOffsetUs = 0
        lastPauseStartUs = 0
        isPaused = false
    }
}
