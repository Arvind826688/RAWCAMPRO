package com.raw.camera.benchmarks

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import kotlin.system.measureTimeMillis

class StorageBenchmark(private val context: Context) {

    data class Result(
        val writeSpeedMBps: Double,
        val totalBytes: Long,
        val timeMs: Long,
        val success: Boolean
    )

    fun runBenchmark(sizeMB: Int = 200): Result {
        // Use external cache dir to simulate actual storage usage if possible, else internal
        val dir = context.getExternalFilesDir(null) ?: context.cacheDir
        val file = File(dir, "benchmark.tmp")
        val bufferSize = 4 * 1024 * 1024 // 4MB buffer (common chunk size)
        val loops = (sizeMB * 1024 * 1024) / bufferSize
        
        val buffer = ByteArray(bufferSize)
        // Fill with some data
        buffer.fill(1)
        
        var success = false
        val timeMs = measureTimeMillis {
            try {
                FileOutputStream(file).use { fos ->
                    for (i in 0 until loops) {
                        fos.write(buffer)
                    }
                    fos.flush()
                    // Force write to disk to measure true IO
                    fos.fd.sync()
                }
                success = true
            } catch (e: Exception) {
                e.printStackTrace()
                success = false
            }
        }
        
        // Cleanup
        try { file.delete() } catch (e: Exception) {}
        
        val speed = if (success && timeMs > 0) {
            (sizeMB.toDouble() / (timeMs / 1000.0))
        } else {
            0.0
        }
        
        return Result(speed, sizeMB * 1024L * 1024L, timeMs, success)
    }
}
