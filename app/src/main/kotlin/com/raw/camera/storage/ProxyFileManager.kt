package com.raw.camera.storage

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProxyFileManager(private val rootDir: File) {

    private val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)

    data class ClipPair(
        val rawFile: String,   // Clip_001.mcraw
        val proxyFile: String  // Clip_001_PROXY.mp4
    )

    fun createNextClipPair(prefix: String = "Clip"): ClipPair {
        val timestamp = dateFormat.format(Date())
        // In professional workflow, usually incrementing index is better than timestamp alone
        // But timestamp is safer for collision. 
        // Let's stick to Clip_Timestamp logic for simplicity or scan dir for index.
        
        val baseName = "${prefix}_${timestamp}"
        
        return ClipPair(
            rawFile = "${baseName}.mcraw",
            proxyFile = "${baseName}_PROXY.mp4"
        )
    }

    fun getProxyFile(rawFileName: String): File {
        // rawFileName: Clip_XYZ.mcraw
        // proxy: Clip_XYZ_PROXY.mp4
        val base = rawFileName.substringBeforeLast(".")
        return File(rootDir, "${base}_PROXY.mp4")
    }

    /**
     * Checks if a clip has a valid proxy.
     */
    fun hasProxy(rawFile: File): Boolean {
        val proxy = getProxyFile(rawFile.name)
        return proxy.exists() && proxy.length() > 0
    }
}
