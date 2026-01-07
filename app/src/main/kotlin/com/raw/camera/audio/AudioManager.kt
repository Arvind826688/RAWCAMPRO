package com.raw.camera.audio

import android.media.AudioFormat
import android.media.MediaCodecInfo
import android.media.MediaFormat

enum class AudioCodec {
    AAC,
    PCM, // LPCM 16-bit
    FLAC // Bonus if supported by container
}

enum class SampleRate(val hz: Int) {
    HZ_44100(44100),
    HZ_48000(48000),
    HZ_96000(96000)
}

enum class ChannelConfiguration(val mask: Int, val count: Int) {
    MONO(AudioFormat.CHANNEL_IN_MONO, 1),
    STEREO(AudioFormat.CHANNEL_IN_STEREO, 2)
}

class AudioManager {

    private var codec = AudioCodec.AAC
    private var sampleRate = SampleRate.HZ_48000
    private var channels = ChannelConfiguration.STEREO
    private var inputSourceStr: String = "DEFAULT" // Mic, Camcorder, Unprocessed
    private var manualGainDb: Float = 0.0f
    private var offsetMs: Int = 0 

    fun configure(
        codec: AudioCodec,
        rate: SampleRate,
        channels: ChannelConfiguration
    ) {
        this.codec = codec
        this.sampleRate = rate
        this.channels = channels
    }

    /**
     * Applies settings to MediaFormat for Encoder (AAC/FLAC).
     */
    fun applyToMediaFormat(format: MediaFormat) {
        format.setInteger(MediaFormat.KEY_SAMPLE_RATE, sampleRate.hz)
        format.setInteger(MediaFormat.KEY_CHANNEL_COUNT, channels.count)
        
        val mime = when (codec) {
            AudioCodec.AAC -> MediaFormat.MIMETYPE_AUDIO_AAC
            AudioCodec.FLAC -> MediaFormat.MIMETYPE_AUDIO_FLAC
            AudioCodec.PCM -> "audio/raw" // Not used for MediaCodec usually, mostly direct mux
        }
        format.setString(MediaFormat.KEY_MIME, mime)
        
        if (codec == AudioCodec.AAC) {
            format.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            format.setInteger(MediaFormat.KEY_BIT_RATE, 256000) // 256kbps High Quality
        }
    }
    
    fun getAudioRecordConfig(): AudioRecordConfig {
        return AudioRecordConfig(
            sampleRate.hz,
            channels.mask,
            AudioFormat.ENCODING_PCM_16BIT // Source is usually PCM 16
        )
    }

    data class AudioRecordConfig(
        val sampleRate: Int,
        val channelMask: Int,
        val encoding: Int
    )
}
