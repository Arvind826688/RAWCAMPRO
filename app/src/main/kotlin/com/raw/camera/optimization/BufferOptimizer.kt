package com.raw.camera.optimization

import android.os.Debug
import android.util.Log
import java.util.concurrent.atomic.AtomicInteger

class BufferOptimizer(
    private val maxBuffers: Int,
    private val criticalThresholdPercent: Int = 90
) {

    private val buffersInUse = AtomicInteger(0)

    fun incrementBufferCount() {
        buffersInUse.incrementAndGet()
    }

    fun decrementBufferCount() {
        buffersInUse.decrementAndGet()
    }

    fun checkPressure(): Boolean {
        // Check 1: Simple Count
        val current = buffersInUse.get()
        val percent = (current * 100) / maxBuffers
        if (percent >= criticalThresholdPercent) {
            Log.w("BufferOptimizer", "Buffer critical! Used: $current/$maxBuffers ($percent%)")
            return true // Pressure HIGH
        }

        // Check 2: Native Heap (Bitmap/ByteBuffer allocations)
        val nativeHeapFree = Runtime.getRuntime().freeMemory()
        // If free memory < 50MB (arbitrary safety net for 4K frame)
        if (nativeHeapFree < 50 * 1024 * 1024) {
             Log.w("BufferOptimizer", "Heap critical! Free: ${nativeHeapFree / 1024 / 1024} MB")
             // return true // Aggressive mode
        }

        return false
    }

    /**
     * Call this when starting a new session to ensure clean state
     */
    fun reset() {
        buffersInUse.set(0)
    }
}
