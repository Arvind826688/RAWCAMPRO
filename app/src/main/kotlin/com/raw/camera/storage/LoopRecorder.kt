package com.raw.camera.storage

import java.io.File
import java.util.LinkedList

/**
 * Manages Loop Recording ("Dashcam Mode").
 * Deletes oldest files to maintain quota.
 */
class LoopRecorder(
    private val directory: File,
    private val maxSizeBytes: Long
) {
    private val recordedFiles = LinkedList<File>()

    /**
     * Call this after a file finishes recording.
     */
    fun onFileCompleted(file: File) {
        recordedFiles.add(file)
        enforceQuota()
    }

    private fun enforceQuota() {
        var currentSize = recordedFiles.sumOf { it.length() }
        
        // Naive logic: if total > max, delete oldest.
        // Better: check total directory size for robustness?
        // Let's stick to tracked queue for simplicity of this session.
        
        while (currentSize > maxSizeBytes && recordedFiles.isNotEmpty()) {
            val oldest = recordedFiles.removeFirst()
            if (oldest.exists()) {
                currentSize -= oldest.length()
                oldest.delete()
            }
        }
    }
}
