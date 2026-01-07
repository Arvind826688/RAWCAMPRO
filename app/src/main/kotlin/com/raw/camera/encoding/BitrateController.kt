package com.raw.camera.encoding

import android.os.Bundle
import android.media.MediaCodec

class BitrateController(
    private val targetBitrate: Int      
) {
    private var currentBitrate = targetBitrate
    
    // Minimal implementation for Day 6
    // In real usage, we'd track frame complexity or network bandwidth
    
    fun getBitrate(): Int {
        return currentBitrate
    }
    
    fun updateBitrate(encoder: MediaCodec, newBitrate: Int) {
        if (newBitrate != currentBitrate) {
            val bundle = Bundle().apply {
                putInt(MediaCodec.PARAMETER_KEY_VIDEO_BITRATE, newBitrate)
            }
            encoder.setParameters(bundle)
            currentBitrate = newBitrate
        }
    }
}
