package com.raw.camera.storage

import java.io.File
import java.io.RandomAccessFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StoragePreallocator {

    /**
     * Pre-allocates space for a file to prevent fragmentation.
     * @param file Target file
     * @param sizeBytes Size to allocate (default 2GB for safety)
     */
    suspend fun preallocate(file: File, sizeBytes: Long = 2_000_000_000L) = withContext(Dispatchers.IO) {
        try {
            RandomAccessFile(file, "rw").use { raf ->
                raf.setLength(sizeBytes)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Truncates the file to the actual used size after recording.
     */
    suspend fun truncate(file: File, usedSize: Long) = withContext(Dispatchers.IO) {
        try {
             RandomAccessFile(file, "rw").use { raf ->
                raf.setLength(usedSize)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
