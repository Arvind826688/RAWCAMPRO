package com.raw.camera.capture

import kotlin.math.sqrt
import java.util.Collections
import java.util.ArrayList

class FrameTimestampSynchronizer {

    data class FrameRateStats(
        val averageFrameTime: Double,       // milliseconds
        val stdDeviation: Double,            // milliseconds
        val jitterPercentage: Double,        // % of average
        val minFrameTime: Double,
        val maxFrameTime: Double
    )

    private val frameTimestamps = ArrayList<Long>()
    private val maxHistorySize = 120 // Keep last ~4-5 seconds at 24fps

    /**
     * Registers a new frame timestamp (in nanoseconds).
     */
    fun registerFrame(hardwareTimestamp: Long) {
        synchronized(frameTimestamps) {
            frameTimestamps.add(hardwareTimestamp)
            if (frameTimestamps.size > maxHistorySize) {
                frameTimestamps.removeAt(0)
            }
        }
    }

    /**
     * Calculates statistics based on currently stored frame history.
     */
    fun getFrameRateStats(): FrameRateStats {
        synchronized(frameTimestamps) {
            if (frameTimestamps.size < 2) {
                return FrameRateStats(0.0, 0.0, 0.0, 0.0, 0.0)
            }

            val durations = mutableListOf<Long>()
            for (i in 1 until frameTimestamps.size) {
                durations.add(frameTimestamps[i] - frameTimestamps[i - 1])
            }

            val avgDuration = durations.average()
            
            // Variance calculation
            val variance = durations.map { 
                val diff = it - avgDuration
                diff * diff 
            }.average()
            
            val stdDev = sqrt(variance)

            return FrameRateStats(
                averageFrameTime = avgDuration / 1_000_000.0,
                stdDeviation = stdDev / 1_000_000.0,
                jitterPercentage = if (avgDuration > 0) (stdDev / avgDuration) * 100 else 0.0,
                minFrameTime = (durations.minOrNull() ?: 0L) / 1_000_000.0,
                maxFrameTime = (durations.maxOrNull() ?: 0L) / 1_000_000.0
            )
        }
    }
    
    fun clear() {
        synchronized(frameTimestamps) {
            frameTimestamps.clear()
        }
    }
}
