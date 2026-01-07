package com.raw.camera.audio

import android.media.AudioManager
import android.media.AudioDeviceInfo
import android.content.Context
import android.os.Build
import kotlin.math.pow

class AudioConfigManager(private val context: Context) {
    
    // Check for external sources (USB, Headset)
    fun getExternalAudioSource(): AudioDeviceInfo? {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val devices = audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS)
        
        return devices.firstOrNull { device ->
            device.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
            device.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
            device.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
            device.type == AudioDeviceInfo.TYPE_AUX_LINE
        }
    }

    /**
     * Simulation of input gain control.
     * Android AudioRecord API doesn't support hardware input gain control on many devices directly via standard API.
     * Often handled by OS AGC or manufacturer extensions.
     * We can implement "Software Gain" (digital boost) on the read buffer.
     */
    fun applySoftwareGain(buffer: ShortArray, readSize: Int, gainDb: Float) {
        if (gainDb == 0f) return
        
        // dB to scalar: scalar = 10^(db/20)
        val scalar = 10.0.pow(gainDb / 20.0).toFloat()
        
        for (i in 0 until readSize) {
            var value = buffer[i].toFloat() * scalar
            // Hard clamp
            if (value > 32767) value = 32767f
            if (value < -32768) value = -32768f
            buffer[i] = value.toInt().toShort()
        }
    }
}
