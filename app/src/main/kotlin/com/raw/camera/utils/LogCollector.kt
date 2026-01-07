package com.raw.camera.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility to dump `logcat` to a file for field diagnostics.
 */
object LogCollector {

    private const val TAG = "LogCollector"

    fun dumpLogs(context: Context): File? {
        val fileName = "rawcam_log_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.txt"
        val logFile = File(context.getExternalFilesDir(null), "logs/$fileName")
        
        return try {
            logFile.parentFile?.mkdirs()
            
            // Execute logcat command
            val process = Runtime.getRuntime().exec("logcat -d -v time -f ${logFile.absolutePath}")
            process.waitFor()
            
            Log.d(TAG, "Logs dumped to: ${logFile.absolutePath}")
            logFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to dump logs", e)
            null
        }
    }

    fun clearLogs() {
        try {
            Runtime.getRuntime().exec("logcat -c")
        } catch (e: IOException) {
            Log.e(TAG, "Failed to clear logs", e)
        }
    }
}
