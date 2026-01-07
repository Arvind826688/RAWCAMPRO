package com.raw.camera.storage

import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

data class McrawHeader(
    val magic: String = "MCRAW",      // 5 bytes
    val version: Byte = 0x04,         // 1 byte
    val width: Int,                   // 4 bytes
    val height: Int,                  // 4 bytes
    val bitDepth: Byte,               // 1 byte (10, 12, 14, 16)
    val bayerPattern: Byte,           // 1 byte
    val frameRate: Float,             // 4 bytes
    val creationDate: Long            // 8 bytes (Epoch)
)

data class FrameMetadata(
    val timestamp: Long,
    val iso: Int,
    val shutterSpeed: Long,
    val whiteBalance: Int
)

class McrawWriter(private val file: File, private val header: McrawHeader) {
    private val channel: FileChannel = FileOutputStream(file).channel
    private val frameIndex = mutableListOf<Long>() // Offset for each frame

    init {
        writeHeader()
    }

    private fun writeHeader() {
        val buffer = ByteBuffer.allocate(256)
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        
        // Magic (5 bytes)
        val magicBytes = header.magic.toByteArray(Charsets.US_ASCII)
        buffer.put(magicBytes.copyOf(5)) 
        
        buffer.put(header.version)
        buffer.putInt(header.width)
        buffer.putInt(header.height)
        buffer.put(header.bitDepth)
        buffer.put(header.bayerPattern)
        buffer.putFloat(header.frameRate)
        buffer.putLong(header.creationDate)
        
        // Pad to 256
        while (buffer.position() < 256) {
            buffer.put(0)
        }
        
        buffer.flip()
        channel.write(buffer)
    }

    fun writeFrame(frameData: ByteArray, metadata: FrameMetadata) {
        // 1. Write Frame Header (Timestamp, ISO, Shutter, etc.)
        // Allocated 64 bytes for frame metadata
        val metaBuffer = ByteBuffer.allocate(64)
        metaBuffer.order(ByteOrder.LITTLE_ENDIAN)
        metaBuffer.putInt(0xFEA50C01.toInt()) // Frame Magic (4 bytes)
        metaBuffer.putLong(metadata.timestamp)
        metaBuffer.putInt(metadata.iso)
        metaBuffer.putLong(metadata.shutterSpeed)
        metaBuffer.putInt(metadata.whiteBalance)
        // Used 4 + 8 + 4 + 8 + 4 = 28 bytes. Remaining 36 bytes padding.
        
        // Pad
        while (metaBuffer.position() < 64) {
             metaBuffer.put(0)
        }
        metaBuffer.flip()

        // 2. Write Raw Payload
        val payloadBuffer = ByteBuffer.wrap(frameData)

        synchronized(this) {
            frameIndex.add(channel.position())
            channel.write(metaBuffer)
            channel.write(payloadBuffer)
        }
    }

    fun close() {
        // Write Index Table at end of file for fast seeking
        // Format: [Count: Int] + [Offset: Long] * Count
        val indexSize = 4 + (frameIndex.size * 8)
        val indexBuffer = ByteBuffer.allocate(indexSize)
        indexBuffer.order(ByteOrder.LITTLE_ENDIAN)
        
        indexBuffer.putInt(frameIndex.size)
        for (offset in frameIndex) {
            indexBuffer.putLong(offset)
        }
        
        indexBuffer.flip()
        
        synchronized(this) {
             val footerPos = channel.position()
             channel.write(indexBuffer)
             
             // Write pointer to index table at the very, very end (last 8 bytes)
             // This allows a reader to seek to End-8, read the Long, and jump to the index.
             val footerPtr = ByteBuffer.allocate(8)
             footerPtr.order(ByteOrder.LITTLE_ENDIAN)
             footerPtr.putLong(footerPos)
             footerPtr.flip()
             channel.write(footerPtr)
        }
        
        channel.close()
    }
}
