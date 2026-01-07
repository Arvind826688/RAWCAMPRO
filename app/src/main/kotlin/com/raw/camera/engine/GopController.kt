package com.raw.camera.engine

import android.media.MediaCodec
import android.os.Bundle

class GopController(private val mediaCodec: MediaCodec) {

    /**
     * Forces an I-Frame (Keyframe) immediately.
     * Useful for segmenting or ensuring seekability.
     */
    fun requestKeyFrame() {
        val params = Bundle()
        params.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME, 0)
        mediaCodec.setParameters(params)
    }

    /**
     * Adjusts bitrate on the fly (VBR/CBR dependent).
     */
    fun dynamicBitrateUpdate(newBitrate: Int) {
        val params = Bundle()
        params.putInt(MediaCodec.PARAMETER_KEY_VIDEO_BITRATE, newBitrate)
        mediaCodec.setParameters(params)
    }
}
