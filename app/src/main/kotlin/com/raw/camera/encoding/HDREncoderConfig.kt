package com.raw.camera.encoding

import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.os.Build
import androidx.annotation.RequiresApi
import com.raw.camera.hdr.HDRProfile

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class HDREncoderConfig(
    private val profile: HDRProfile,
    private val width: Int,
    private val height: Int,
    private val bitrate: Int,
    private val frameRate: Int
) {

    fun createMediaFormat(): MediaFormat {
        val mimeType = "video/hevc" // H.265 required for HDR
        val format = MediaFormat.createVideoFormat(mimeType, width, height)
        
        // Base settings
        format.setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
        format.setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)

        // Set HDR color space settings
        when (profile) {
            HDRProfile.HLG10 -> {
                format.setInteger(
                    MediaFormat.KEY_COLOR_FORMAT,
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUVP010
                )
                format.setInteger(
                    MediaFormat.KEY_COLOR_TRANSFER,
                    MediaFormat.COLOR_TRANSFER_HLG
                )
                format.setInteger(
                    MediaFormat.KEY_PROFILE,
                    MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10
                )
                format.setInteger(
                    MediaFormat.KEY_COLOR_RANGE,
                    MediaFormat.COLOR_RANGE_FULL
                )
            }
            HDRProfile.HDR10 -> {
                format.setInteger(
                    MediaFormat.KEY_COLOR_FORMAT,
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUVP010
                )
                format.setInteger(
                    MediaFormat.KEY_COLOR_TRANSFER,
                    MediaFormat.COLOR_TRANSFER_ST2084
                )
                format.setInteger(
                    MediaFormat.KEY_PROFILE,
                    MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10HDR10
                )
                format.setInteger(
                    MediaFormat.KEY_COLOR_RANGE,
                    MediaFormat.COLOR_RANGE_LIMITED
                )
            }
            HDRProfile.HDR10PLUS -> {
                format.setInteger(
                    MediaFormat.KEY_COLOR_FORMAT,
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUVP010
                )
                format.setInteger(
                    MediaFormat.KEY_COLOR_TRANSFER,
                    MediaFormat.COLOR_TRANSFER_ST2084
                )
                // Note: HDR10+ profile constant might vary by API level, using generic 10 or specific if available
                // Using Main10 as base for safety if specific HDR10+ constant not found
                format.setInteger(
                    MediaFormat.KEY_PROFILE,
                    MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10HDR10Plus
                )
                 format.setInteger(
                    MediaFormat.KEY_COLOR_RANGE,
                    MediaFormat.COLOR_RANGE_LIMITED
                )
            }
            HDRProfile.SDR -> {
                format.setInteger(
                    MediaFormat.KEY_COLOR_FORMAT,
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
                )
                format.setInteger(
                    MediaFormat.KEY_COLOR_TRANSFER,
                    MediaFormat.COLOR_TRANSFER_SDR_VIDEO
                )
                format.setInteger(
                    MediaFormat.KEY_PROFILE,
                    MediaCodecInfo.CodecProfileLevel.HEVCProfileMain
                )
                format.setInteger(
                    MediaFormat.KEY_COLOR_RANGE,
                    MediaFormat.COLOR_RANGE_LIMITED
                )
            }
            else -> {
                // Fallback to SDR
            }
        }

        // Set color standard (BT2020 for HDR, BT709 for SDR)
        val colorStandard = when (profile) {
            HDRProfile.SDR -> MediaFormat.COLOR_STANDARD_BT709
            else -> MediaFormat.COLOR_STANDARD_BT2020
        }
        format.setInteger(MediaFormat.KEY_COLOR_STANDARD, colorStandard)

        return format
    }
}
