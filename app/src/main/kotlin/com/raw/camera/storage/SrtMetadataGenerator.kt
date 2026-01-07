package com.raw.camera.storage

import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates .SRT subtitle files containing per-frame/per-second metadata.
 * Useful for overlaying ISO, Shutter, GPS in post.
 */
class SrtMetadataGenerator(
    private val outputFile: File
) {
    private var entryCount = 1
    private var writer: FileWriter? = null
    private val timeFormat = SimpleDateFormat("HH:mm:ss,SSS", Locale.US)
    private var startTimeMs: Long = 0

    fun start() {
        writer = FileWriter(outputFile)
        startTimeMs = System.currentTimeMillis()
    }

    /**
     * Adds an SRT entry.
     * @param iso Current ISO.
     * @param shutterSpeed Current Shutter String (e.g. "1/48").
     * @param location Lat/Long string or empty.
     */
    fun addEntry(iso: Int, shutterSpeed: String, location: String) {
        val now = System.currentTimeMillis()
        val elapsed = now - startTimeMs
        
        // Simple 1-second duration per entry for this implementation, 
        // or finer if called more often. 
        // SRT format:
        // 1
        // 00:00:00,000 --> 00:00:01,000
        // ISO: 800  Shutter: 1/50  GPS: ...
        
        val startStr = formatTime(elapsed)
        // Assume this entry lasts 1 second or until next?
        // Let's just say 1 second duration for readability
        val endStr = formatTime(elapsed + 1000)
        
        try {
            writer?.append("$entryCount\n")
            writer?.append("$startStr --> $endStr\n")
            writer?.append("ISO: $iso | Shutter: $shutterSpeed")
            if (location.isNotEmpty()) {
                writer?.append(" | Loc: $location")
            }
            writer?.append("\n\n")
            writer?.flush()
            entryCount++
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun formatTime(millis: Long): String {
        // SimpleDateFormat handles absolute time, but specific UTC might be needed.
        // For SRT relative to video start, we construct manually usually: HH:MM:SS,mmm
        val hours = millis / 3600000
        val remainder = millis % 3600000
        val mins = remainder / 60000
        val rem2 = remainder % 60000
        val secs = rem2 / 1000
        val ms = rem2 % 1000
        
        return "%02d:%02d:%02d,%03d".format(hours, mins, secs, ms)
    }

    fun stop() {
        try {
            writer?.close()
        } catch (e: Exception) {}
    }
}
