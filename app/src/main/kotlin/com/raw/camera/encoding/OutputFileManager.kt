package com.raw.camera.encoding

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OutputFileManager(private val baseDirectory: File) {
    
    init {
        if (!baseDirectory.exists()) {
            baseDirectory.mkdirs()
        }
    }
    
    enum class ContainerFormat {
        MP4,
        MKV,
        MOV
    }
    
    fun generateOutputPath(
        timestamp: Long = System.currentTimeMillis(),
        format: ContainerFormat = ContainerFormat.MP4
    ): String {
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
        val dateString = dateFormat.format(Date(timestamp))
        val extension = when (format) {
            ContainerFormat.MP4 -> "mp4"
            ContainerFormat.MKV -> "mkv"
            ContainerFormat.MOV -> "mov"
        }
        return File(baseDirectory, "RAW_${dateString}.$extension").absolutePath
    }
    
    fun getLatestFile(): File? {
        return baseDirectory.listFiles()
            ?.filter { it.isFile && it.name.startsWith("RAW_") }
            ?.maxByOrNull { it.lastModified() }
    }
    
    /**
     * Returns all recorded files sorted by date descending (newest first).
     */
    fun getFiles(): List<File> {
        return baseDirectory.listFiles()
            ?.filter { it.isFile && (it.name.startsWith("RAW_") || it.extension in listOf("mp4", "mkv", "mov", "dng")) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }
    
    /**
     * Deletes a file and returns true if successful.
     */
    fun deleteFile(file: File): Boolean {
        return try {
            file.delete()
        } catch (e: Exception) {
            false
        }
    }
}
