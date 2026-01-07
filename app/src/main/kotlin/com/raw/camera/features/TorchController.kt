package com.raw.camera.features

import android.hardware.camera2.CameraManager
import android.util.Log

/**
 * Controls the camera flash unit essentially as a torch (flashlight).
 * Separate from Capture Request "Flash" mode.
 * Uses CameraManager.setTorchMode() which is available even when camera is not open (on some devices),
 * or when camera IS open (on most modern devices).
 */
import android.content.Context

class TorchController(context: Context) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    companion object {
        private const val TAG = "TorchController"
    }

    private var isTorchOn = false
    private var currentCameraId: String? = null

    /**
     * Toggles the torch for the given camera ID.
     * Note: Typically only back-facing cameras have a flash unit.
     */
    fun toggleTorch(cameraId: String, callback: ((Boolean) -> Unit)? = null) {
        try {
            // If switching cameras, ensure we know the state. 
            // In a real app we might want to register a TorchCallback to track state accurately.
            // For now, we toggle based on internal state tracking or assume off if ID changes.
            if (currentCameraId != cameraId) {
                isTorchOn = false
                currentCameraId = cameraId
            }

            val newState = !isTorchOn
            
            // Note: This might throw if camera does not have a flash unit.
            cameraManager.setTorchMode(cameraId, newState)
            isTorchOn = newState
            Log.d(TAG, "Set torch mode for $cameraId to $newState")
            callback?.invoke(isTorchOn)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle torch for camera $cameraId", e)
            callback?.invoke(isTorchOn) // Return current state (unchanged)
        }
    }

    /**
     * Ensures torch is off. Useful when pausing app or switching modes.
     */
    fun turnOff() {
        if (isTorchOn && currentCameraId != null) {
             try {
                cameraManager.setTorchMode(currentCameraId!!, false)
                isTorchOn = false
                Log.d(TAG, "Torch turned off via clean exit.")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to turn off torch", e)
            }
        }
    }
}
