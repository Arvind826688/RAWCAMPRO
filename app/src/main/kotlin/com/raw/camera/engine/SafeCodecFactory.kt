package com.raw.camera.engine

import android.media.MediaCodec
import android.media.MediaFormat
import java.io.IOException

object SafeCodecFactory {

    /**
     * Attempts to create a hardware encoder, falling back to Google software encoder if it fails.
     */
    fun createEncoder(mimeType: String): MediaCodec {
        return try {
            MediaCodec.createEncoderByType(mimeType)
        } catch (e: IOException) {
            // Fallback trial
            try {
                // Known SW names
                val swName = when (mimeType) {
                    MediaFormat.MIMETYPE_VIDEO_AVC -> "c2.android.avc.encoder" // Newer
                    MediaFormat.MIMETYPE_VIDEO_HEVC -> "c2.android.hevc.encoder"
                    else -> "OMX.google.h264.encoder" // Older
                }
                MediaCodec.createByCodecName(swName)
            } catch (e2: Exception) {
                // Total failure
                throw RuntimeException("No suitable encoder found for $mimeType")
            }
        }
    }
}
