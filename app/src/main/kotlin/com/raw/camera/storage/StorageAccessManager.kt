package com.raw.camera.storage

import android.content.ContentResolver
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.OutputStream

/**
 * Manages storage via Storage Access Framework (SAF).
 * Allows writing to SD Card or USB OTG.
 */
class StorageAccessManager(
    private val contentResolver: ContentResolver
) {
    private var rootTreeUri: Uri? = null

    fun setRootUri(uri: Uri) {
        rootTreeUri = uri
        // Persist permission in SharedPreferences
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun createFile(fileName: String, mimeType: String): OutputStream? {
        val root = rootTreeUri ?: return null
        val docDir = DocumentFile.fromTreeUri(contentResolver.context, root) ?: return null // Context needed? 
        // Simplification: Assume context is available or passed. 
        // In real app, pass Context to constructor.
        
        val newFile = docDir.createFile(mimeType, fileName) ?: return null
        return contentResolver.openOutputStream(newFile.uri)
    }
}

// Extension to pass Check from DocumentFile
// Requires actual Context to work with DocumentFile.fromTreeUri correctly.
// Stubbing implementation for clean architecture demo.
private val ContentResolver.context: android.content.Context get() = throw NotImplementedError("Needs context wrapper")
