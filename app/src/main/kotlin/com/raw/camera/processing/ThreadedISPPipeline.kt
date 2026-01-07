package com.raw.camera.processing

import com.raw.camera.capture.ImageReaderHandler
import java.nio.ByteBuffer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicBoolean

class ThreadedISPPipeline(
    private val width: Int,
    private val height: Int,
    private val config: ISPConfig,
    private val numWorkers: Int = 4
) {

    private val executor: ExecutorService = Executors.newFixedThreadPool(numWorkers)
    private val isRunning = AtomicBoolean(true)
    
    // Output queue for processed frames (could be consumed by EncodingPipeline)
    // We store the result wrapper. 
    // Note: Start/Stop lifecycle management is crucial here.
    
    fun processFrameAsync(
        rawFrame: ImageReaderHandler.RawFrameData, 
        outputRgbBuffer: ByteBuffer, 
        callback: (ISPResult) -> Unit
    ) {
        if (!isRunning.get()) return

        executor.submit {
            // Need thread-local resources or efficient resource sharing?
            // ISPPipeline creates ColorController which is lightweight.
            // NativeProcessor calls are static/singleton stateless (except internal JNI env which is thread-fine).
            
            // We create a mini pipeline instance or just call functional logic?
            // Existing ISPPipeline class has state (ColorCorrectionController).
            // Let's instantiate a local pipeline or reuse a thread-local one if initialization was expensive.
            // For now, creating a cheap wrapper is fine, but NativeProcessor is what matters.
            
            val pipeline = ISPPipeline(width, height, config)
            val result = pipeline.processFrame(rawFrame, outputRgbBuffer)
            callback(result)
        }
    }
    
    fun shutdown() {
        isRunning.set(false)
        executor.shutdown()
        try {
            if (!executor.awaitTermination(500, TimeUnit.MILLISECONDS)) {
                executor.shutdownNow()
            }
        } catch (e: InterruptedException) {
            executor.shutdownNow()
        }
    }
}
