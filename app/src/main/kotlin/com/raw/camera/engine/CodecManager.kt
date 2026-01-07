package com.raw.camera.engine

import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.os.Build

enum class BitrateMode(val mode: Int) {
    CQ(MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CQ),
    VBR(MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_VBR),
    CBR(MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CBR)
}

enum class CodecProfile(val value: Int) {
    AVC_BASELINE(MediaCodecInfo.CodecProfileLevel.AVCProfileBaseline),
    AVC_MAIN(MediaCodecInfo.CodecProfileLevel.AVCProfileMain),
    AVC_HIGH(MediaCodecInfo.CodecProfileLevel.AVCProfileHigh),
    HEVC_MAIN(MediaCodecInfo.CodecProfileLevel.HEVCProfileMain),
    HEVC_MAIN10(MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10)
}

class CodecManager {

    fun applyAdvancedSettings(
        format: MediaFormat,
        bitrateMode: BitrateMode,
        profile: CodecProfile,
        iFrameInterval: Int // GOP size in seconds (or fractional?) API takes seconds usually.
    ) {
        // Bitrate Mode
        format.setInteger(MediaFormat.KEY_BITRATE_MODE, bitrateMode.mode)
        
        // Keyframe Interval (GOP)
        // Standard API is seconds. 0 = All-Intra (sort of/often buggy), -1 doesn't exist.
        // If iFrameInterval is 0, we might need to manually trigger frames?
        // Let's stick to standard seconds for now.
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, iFrameInterval)
        
        // Profile & Level
        // Note: Setting profile usually requires setting level too, or 0/unknown.
        // And it only works if encoder supports it.
        format.setInteger(MediaFormat.KEY_PROFILE, profile.value)
        
        // Level - usually auto, but if we wanted to force:
        // format.setInteger(MediaFormat.KEY_LEVEL, MediaCodecInfo.CodecProfileLevel.AVCLevel51)
        
        // Quality (CQ only)
        if (bitrateMode == BitrateMode.CQ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // 0-100 scale? Hardware dependent.
                // Usually not exposed cleanly in standard API keys without vendor extensions 
                // but KEY_QUALITY is sometimes checked.
                // Or KEY_FLAC_COMPRESSION_LEVEL etc.
                // For Video, it's often implicit in bitrate for non-CQ.
                // For CQ, API 29+ allows setting target quality if mode is CQ? 
                // Actually MediaFormat.KEY_QUALITY is for encoding quality (speed/quality trade-off).
                // API 28+ introduced KEY_VIDEO_QP_MAX etc. 
                // Let's leave standard keys for now.
            }
        }
        
        // Optimization
        format.setInteger(MediaFormat.KEY_PRIORITY, 0) // Real-time
    }
}
