package com.raw.camera.storage

import android.os.Handler
import android.os.Looper
import android.util.Log
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Monitors available storage space during recording.
 * Polls every second and alerts if critical threshold is reached.
 */
class StorageMonitor(
    private val storageRoot: File,
    private val listener: Listener,
    private val spaceProvider: (File) -> Long = { it.usableSpace }
) {

    interface Listener {
        fun onStorageCritical() // < 500MB
        fun onStorageLow(remainingBytes: Long) // Warning level
        fun onStorageUpdate(remainingBytes: Long, remainingSeconds: Long)
    }

    private val estimator = StorageEstimator()
    private val handler = Handler(Looper.getMainLooper())
    private val isMonitoring = AtomicBoolean(false)
    private var currentBitrateBytesPerSec: Long = 0

    private val pollRunnable = object : Runnable {
        override fun run() {
            if (!isMonitoring.get()) return

            checkStorage()
            handler.postDelayed(this, 1000)
        }
    }

    fun startMonitoring(estimatedBitrateBytesPerSec: Long) {
        currentBitrateBytesPerSec = estimatedBitrateBytesPerSec
        if (isMonitoring.compareAndSet(false, true)) {
            Log.d(TAG, "Storage monitoring started. Target bitrate: $estimatedBitrateBytesPerSec B/s")
            handler.post(pollRunnable)
        }
    }

    fun stopMonitoring() {
        if (isMonitoring.compareAndSet(true, false)) {
            handler.removeCallbacks(pollRunnable)
            Log.d(TAG, "Storage monitoring stopped.")
        }
    }

    private fun checkStorage() {
        try {
            val usableSpace = spaceProvider(storageRoot)
            val remainingSeconds = estimator.calculateRemainingSeconds(currentBitrateBytesPerSec, storageRoot)
            
            listener.onStorageUpdate(usableSpace, remainingSeconds)

            if (usableSpace < 500 * 1024 * 1024) { // 500 MB
               Log.e(TAG, "Critical Storage! Remaining: ${usableSpace / 1024 / 1024} MB")
               listener.onStorageCritical()
            } else if (usableSpace < 1024 * 1024 * 1024) { // 1 GB
                listener.onStorageLow(usableSpace)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking storage", e)
        }
    }

    companion object {
        private const val TAG = "StorageMonitor"
    }
}
