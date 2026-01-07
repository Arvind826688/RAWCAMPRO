package com.raw.camera.encoding

import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import com.raw.camera.capture.ImageReaderHandler
import com.raw.camera.processing.ISPPipeline
import java.nio.ByteBuffer
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import com.raw.camera.util.PerformanceProfiler

class EncodingPipeline(
    private val ispPipeline: ISPPipeline,
    private val encoder: MediaCodecManager,
    private val width: Int,
    private val height: Int
) {

    private val frameQueue = LinkedBlockingQueue<ImageReaderHandler.RawFrameData>(30)
    private val isRunning = AtomicBoolean(false)
    private val encodingThread = HandlerThread("EncodingWorker").apply { start() }
    private val encodingHandler = Handler(encodingThread.looper)

    // Buffers
    private val rgbBuffer = ByteBuffer.allocateDirect(width * height * 3)
    private val yuvBuffer = ByteArray(width * height * 3 / 2)

    fun start() {
        if (isRunning.getAndSet(true)) return
        encoder.init()
        encodingHandler.post(::processLoop)
    }

    fun stop() {
        if (!isRunning.getAndSet(false)) return
        encoder.stop()
        encodingThread.quitSafely()
    }

    fun queueFrame(frame: ImageReaderHandler.RawFrameData) {
        if (!isRunning.get()) return
        if (!frameQueue.offer(frame)) {
            Log.w(TAG, "Frame queue full, dropping frame")
        }
    }

    private fun processLoop() {
        while (isRunning.get()) {
            try {
                val frame = frameQueue.poll(100, TimeUnit.MILLISECONDS) ?: continue

                // 1. ISP Processing (RAW -> RGB)
                PerformanceProfiler.start("ISP")
                rgbBuffer.clear()
                val ispResult = ispPipeline.processFrame(frame, rgbBuffer)
                val ispTime = PerformanceProfiler.stop("ISP")

                if (ispResult.success) {
                    // 2. Color Conversion (RGB -> YUV420SemiPlanar)
                    PerformanceProfiler.start("YUV_CNV")
                    // Note: This was updated to use NativeProcessor in previous concept, 
                    // but the file might still have the kotlin impl?
                    // Let's check if 'native_camera.kt' update was propagated to usage.
                    // The User's file content shows `rgbToYuv420(rgbBuffer, yuvBuffer, width, height)`
                    // which is the private kotlin function. We should switch to Native.
                    
                    // We need to import NativeProcessor
                    com.raw.camera.processing.NativeProcessor.convertRgbToYuv420(rgbBuffer, ByteBuffer.wrap(yuvBuffer), width, height)
                    
                    val cnvTime = PerformanceProfiler.stop("YUV_CNV")

                    // 3. Encode - Note: MediaCodecManager uses Surface input, not buffer input
                    // In production, frames would be rendered to encoder's input Surface via OpenGL
                    // For now, we just log the timing
                    PerformanceProfiler.start("ENCODE")
                    val ptsUs = frame.timestamp / 1000
                    // Frame ready for encoding at pts: $ptsUs
                    val encTime = PerformanceProfiler.stop("ENCODE")
                    
                    if (frame.timestamp % 30 == 0L) { // Log occasionally
                         Log.d(TAG, "Timings: ISP=$ispTime ms, CNV=$cnvTime ms, ENC=$encTime ms")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "Encoding loop error", e)
            }
        }
    }

    // Naive RGB to NV12 (YUV420SP) implementation
    // Future: Move to C++/NEON
    private fun rgbToYuv420(rgb: ByteBuffer, yuv: ByteArray, width: Int, height: Int) {
        rgb.rewind()
        val frameSize = width * height
        var yIndex = 0
        var uvIndex = frameSize
        
        // This is extremely slow in Java loop. 
        // Only for functional verification in Week 6.
        for (j in 0 until height) {
            for (i in 0 until width) {
                val r = rgb.get().toInt() and 0xFF
                val g = rgb.get().toInt() and 0xFF
                val b = rgb.get().toInt() and 0xFF

                // Y
                var y = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                if (y < 0) y = 0
                if (y > 255) y = 255
                yuv[yIndex++] = y.toByte()

                // UV (NV12: UV interleaved)
                // Subsample: only even rows and cols
                if (j % 2 == 0 && i % 2 == 0) {
                    var u = (-0.169 * r - 0.331 * g + 0.500 * b + 128).toInt()
                    var v = (0.500 * r - 0.419 * g - 0.081 * b + 128).toInt()

                    if (u < 0) u = 0; if (u > 255) u = 255
                    if (v < 0) v = 0; if (v > 255) v = 255

                    yuv[uvIndex++] = u.toByte()
                    yuv[uvIndex++] = v.toByte()
                }
            }
        }
    }

    companion object {
        private const val TAG = "EncodingPipeline"
    }
}
