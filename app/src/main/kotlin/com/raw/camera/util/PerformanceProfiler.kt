package com.raw.camera.util

import android.util.Log

/**
 * Simple performance profiler for measuring execution times.
 */
object PerformanceProfiler {
    private const val TAG = "PerformanceProfiler"
    private val startTimes = mutableMapOf<String, Long>()
    
    fun start(tag: String) {
        startTimes[tag] = System.nanoTime()
    }
    
    fun stop(tag: String): Long {
        val startTime = startTimes.remove(tag) ?: return 0L
        val elapsedNs = System.nanoTime() - startTime
        val elapsedMs = elapsedNs / 1_000_000
        return elapsedMs
    }
    
    fun stopAndLog(tag: String) {
        val ms = stop(tag)
        Log.d(TAG, "$tag: $ms ms")
    }
}
