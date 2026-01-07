package com.raw.camera.storage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import androidx.activity.result.ActivityResultLauncher
import androidx.documentfile.provider.DocumentFile

/**
 * Manages External USB-C Storage via Storage Access Framework (SAF).
 * Extracts raw FileDescriptors for C++ Native Writer.
 */
class UsbStorageManager(private val context: Context) {

    private var rootUri: Uri? = null

    /**
     * Persist permission permission so we don't ask every time.
     */
    fun onPermissionResult(uri: Uri) {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        rootUri = uri
    }

    /**
     * Creates a new file in the selected directory and returns its native FD.
     * The FD is detached so it must be closed by the caller (C++ side).
     * @param fileName Name of file (e.g. clip_001.mcraw)
     * @param mimeType MIME type (e.g. application/octet-stream)
     * @return Native File Descriptor (int) or -1 if failed.
     */
    fun createNativeFile(fileName: String, mimeType: String = "application/octet-stream"): Int {
        val root = rootUri ?: return -1
        
        return try {
            val dir = DocumentFile.fromTreeUri(context, root) ?: return -1
            val file = dir.createFile(mimeType, fileName) ?: return -1
            
            val pfd: ParcelFileDescriptor? = context.contentResolver.openFileDescriptor(file.uri, "rw")
            
            // Critical: Detach FD so Java GC doesn't close it while C++ is writing
            pfd?.detachFd() ?: -1
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        }
    }
    
    fun isConfigured(): Boolean = rootUri != null
    
    /**
     * Helper to verify write speed capability (Java side check, naive).
     */
    fun checkWriteAccess(): Boolean {
        return try {
            val fd = createNativeFile("test_write_access.tmp")
            if (fd != -1) {
                // Close immediately since this is just a check
                android.os.ParcelFileDescriptor.adoptFd(fd).close()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
