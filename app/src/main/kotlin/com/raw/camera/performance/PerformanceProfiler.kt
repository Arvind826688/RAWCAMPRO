package com.raw.camera.performance

object PerformanceProfiler {
    private val timings = java.util.concurrent.ConcurrentHashMap<String, Long>()

    fun start(stage: String) {
        timings[stage] = System.nanoTime()
    }

    fun stop(stage: String): Double {
        val start = timings[stage] ?: return 0.0
        val end = System.nanoTime()
        return (end - start) / 1_000_000.0
    }
}
