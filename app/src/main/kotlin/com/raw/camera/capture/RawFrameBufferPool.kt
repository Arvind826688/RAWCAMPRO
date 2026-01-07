package com.raw.camera.capture

import java.util.concurrent.LinkedBlockingDeque
import java.util.concurrent.atomic.AtomicInteger

class RawFrameBufferPool(
    private val maxBuffers: Int = 16,
    private val frameWidth: Int,
    private val frameHeight: Int,
    private val pixelFormat: PixelFormat = PixelFormat.RAW_16BIT
) {
    enum class PixelFormat(val bytesPerPixel: Int) {
        RAW_8BIT(1),
        RAW_10BIT(2),
        RAW_12BIT(2),
        RAW_16BIT(2)
    }

    private val bufferPool = LinkedBlockingDeque<ByteArray>(maxBuffers)
    private val buffersInUse = AtomicInteger(0)

    init {
        val bufferSize = frameWidth * frameHeight * pixelFormat.bytesPerPixel
        repeat(maxBuffers) {
            bufferPool.offer(ByteArray(bufferSize))
        }
    }

    /**
     * Acquires a pre-allocated buffer from the pool.
     * Returns null if the pool is exhausted (backpressure).
     */
    fun acquireBuffer(): ByteArray? {
        // Atomic check to prevent over-subscription
        if (buffersInUse.get() >= maxBuffers) {
            return null
        }
        
        val buffer = bufferPool.poll()
        if (buffer != null) {
            buffersInUse.incrementAndGet()
            return buffer
        }
        return null
    }

    /**
     * Releases a buffer back to the pool for reuse.
     */
    fun releaseBuffer(buffer: ByteArray) {
        if (bufferPool.offer(buffer)) {
            buffersInUse.decrementAndGet()
        } else {
            // Should never happen if logic is correct, but safe fallback
            // Log warning in production
        }
    }

    /**
     * Returns current utilization percentage (0.0 to 1.0).
     */
    fun getUtilization(): Float = buffersInUse.get().toFloat() / maxBuffers
    
    fun getAvailableCount(): Int = maxBuffers - buffersInUse.get()
}
