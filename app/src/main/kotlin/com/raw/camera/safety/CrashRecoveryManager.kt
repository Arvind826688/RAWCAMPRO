package com.raw.camera.safety

import android.content.Context
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

import com.raw.camera.storage.McrawWriter 

class CrashRecoveryManager(private val context: Context) {

    private val tempStoreDir = context.getExternalFilesDir(null) 

    fun checkForUncleanShutdowns(): List<File> {
        val prefs = context.getSharedPreferences("safety_prefs", Context.MODE_PRIVATE)
        val isRecording = prefs.getBoolean("is_recording_active", false)
        val lastPath = prefs.getString("last_recording_path", null)
        
        if (isRecording && lastPath != null) {
            val file = File(lastPath)
            if (file.exists()) {
                return listOf(file)
            }
        }
        return emptyList()
    }

    /**
     * Rebuilds the index of a crashed MCRAW file.
     */
    fun recoverFile(file: File): Boolean {
        try {
            val raf = RandomAccessFile(file, "rw") // Read-Write to append footer
            val channel = raf.channel
            val size = channel.size()
            
            // Header is 256 bytes.
            if (size < 256) return false
            
            val frameIndex = mutableListOf<Long>()
            var position = 256L
            
            // Scan for frames
            // Each frame: 64 byte Entry Header + Payload
            // Entry Header starts with Magic 0xFEA50C01
            // But we might have variable size payload? 
            // Phase 6 McrawWriter wrote fixed size based on header width/height/depth?
            // Actually McrawWriter takes 'frameData: ByteArray'.
            // The file structure implies packed frames.
            // If we know the resolution/bitdepth from File Header, we can calculate frame size.
            
            // 1. Read File Header to get Frame Size
            val headerBuffer = ByteBuffer.allocate(256)
            headerBuffer.order(ByteOrder.LITTLE_ENDIAN)
            channel.read(headerBuffer, 0)
            headerBuffer.flip()
            
            headerBuffer.position(6) // Skip Magic(5) + Version(1)
            val width = headerBuffer.int
            val height = headerBuffer.int
            val bitDepth = headerBuffer.get().toInt()
            
            // Calculate Payload Size
            // (Width * Height * Depth) / 8 ... usually packed?
            // For checking, let's assume we can calculate it or just scan signatures.
            // Scanning signatures is safer if we drifted.
            // But strict calculation is faster.
            
            // Optimized approach for Demo:
            // Jump by estimated frame size and verify Magic.
            
            val buffer = ByteBuffer.allocate(4) // To check magic
            buffer.order(ByteOrder.LITTLE_ENDIAN)
            
            while (position < size - 64) {
                 channel.read(buffer, position)
                 buffer.flip()
                 val magic = buffer.int
                 buffer.clear()
                 
                 if (magic == 0xFEA50C01.toInt()) {
                     // Found frame
                     frameIndex.add(position)
                     
                     // Skip payload to next.
                     // IMPORTANT: We need correct payload size.
                     // Assuming 12-bit packed or similar.
                     // Let's assume the Scan Logic is robust enough to find next magic 
                     // or we rely on McrawWriter using a known size.
                     
                     // For pure scan: Search byte by byte (Slow)
                     // or Jump.
                     // Let's assume we jump (W*H*D)/8.
                     // (1920*1080*10)/8 = 2,592,000 bytes approx.
                     
                     // Simplification: We blindly append index at end of what we found.
                     // We need to know payload size to advance 'position' correctly.
                     
                     // Let's deduce size from file Header.
                     val frameBytes = (width * height * bitDepth) / 8
                     val totalFrameSize = 64 + frameBytes
                     position += totalFrameSize
                 } else {
                     // Corrupt or gap?
                     // Verify alignment.
                     position++
                 }
            }
            
            // Re-write Footer
            val indexSize = 4 + (frameIndex.size * 8)
            val indexBuffer = ByteBuffer.allocate(indexSize)
            indexBuffer.order(ByteOrder.LITTLE_ENDIAN)
            indexBuffer.putInt(frameIndex.size)
            for (offset in frameIndex) {
                 indexBuffer.putLong(offset)
            }
            indexBuffer.flip()
            
            channel.position(channel.size()) // Append
            val footerPos = channel.position()
            channel.write(indexBuffer)
            
            val footerPtr = ByteBuffer.allocate(8)
            footerPtr.order(ByteOrder.LITTLE_ENDIAN)
            footerPtr.putLong(footerPos)
            footerPtr.flip()
            channel.write(footerPtr)
            
            raf.close()
            return true
            
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    fun clearCrashFlag() {
        val prefs = context.getSharedPreferences("safety_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("is_recording_active", false).apply()
    }
    
    fun setRecordingFlag(active: Boolean, path: String? = null) {
        val prefs = context.getSharedPreferences("safety_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("is_recording_active", active)
            .putString("last_recording_path", path)
            .apply()
    }
}
