package com.raw.camera.audio

import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.AudioEffect
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import android.util.Log

/**
 * Manages advanced audio processing effects (DSP) for the audio recording session.
 * Handles Hardware-accelerated Noise Suppression (NS), Automatic Gain Control (AGC), outputting status.
 */
class AudioProcessorConfig(private val audioSessionId: Int) {

    private var noiseSuppressor: NoiseSuppressor? = null
    private var automaticGainControl: AutomaticGainControl? = null
    private var echoCanceler: AcousticEchoCanceler? = null

    init {
        Log.d(TAG, "Initializing AudioProcessorConfig for Session ID: $audioSessionId")
    }

    /**
     * Attempts to enable or disable Noise Suppression (NS).
     * @return True if the requested state was successfully set, False if not supported or failed.
     */
    fun setNoiseSuppression(enabled: Boolean): Boolean {
        if (!NoiseSuppressor.isAvailable()) {
            Log.w(TAG, "NoiseSuppressor is not available on this device.")
            return false
        }

        return try {
            if (noiseSuppressor == null) {
                noiseSuppressor = NoiseSuppressor.create(audioSessionId)
            }
            noiseSuppressor?.enabled = enabled
            Log.d(TAG, "NoiseSuppressor set to: $enabled")
            noiseSuppressor?.enabled == enabled
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set NoiseSuppressor", e)
            false
        }
    }

    /**
     * Attempts to enable or disable Automatic Gain Control (AGC).
     * @return True if the requested state was successfully set, False if not supported or failed.
     */
    fun setAutomaticGainControl(enabled: Boolean): Boolean {
        if (!AutomaticGainControl.isAvailable()) {
            Log.w(TAG, "AutomaticGainControl is not available on this device.")
            return false
        }

        return try {
            if (automaticGainControl == null) {
                automaticGainControl = AutomaticGainControl.create(audioSessionId)
            }
            automaticGainControl?.enabled = enabled
            Log.d(TAG, "AutomaticGainControl set to: $enabled")
            automaticGainControl?.enabled == enabled
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set AutomaticGainControl", e)
            false
        }
    }
    
     /**
     * Attempts to enable or disable Acoustic Echo Canceler (AEC).
     * Useful if recording while playing back audio (rare but possible in specialized use cases).
     */
    fun setEchoCancellation(enabled: Boolean): Boolean {
         if (!AcousticEchoCanceler.isAvailable()) {
            Log.w(TAG, "AcousticEchoCanceler is not available on this device.")
            return false
        }
        
        return try {
            if (echoCanceler == null) {
                echoCanceler = AcousticEchoCanceler.create(audioSessionId)
            }
            echoCanceler?.enabled = enabled
             Log.d(TAG, "AcousticEchoCanceler set to: $enabled")
            echoCanceler?.enabled == enabled
        } catch (e: Exception) {
             Log.e(TAG, "Failed to set AcousticEchoCanceler", e)
            false
        }
    }

    /**
     * Release all attached audio effects.
     * MUST be called when the AudioRecord session is released.
     */
    fun release() {
        try {
            noiseSuppressor?.release()
            automaticGainControl?.release()
            echoCanceler?.release()
            noiseSuppressor = null
            automaticGainControl = null
            echoCanceler = null
            Log.d(TAG, "Audio effects released.")
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing audio effects", e)
        }
    }

    companion object {
        private const val TAG = "AudioProcessorConfig"
        
        fun isNsAvailable() = NoiseSuppressor.isAvailable()
        fun isAgcAvailable() = AutomaticGainControl.isAvailable()
    }
}
