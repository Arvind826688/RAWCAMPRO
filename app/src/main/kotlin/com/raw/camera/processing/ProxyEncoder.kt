package com.raw.camera.processing

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.view.Surface
import java.io.File
import java.io.IOException

class ProxyEncoder {

    private var mediaCodec: MediaCodec? = null
    private var mediaMuxer: MediaMuxer? = null
    private var inputSurface: Surface? = null
    private var trackIndex = -1
    private var isMuxerStarted = false
    private val bufferInfo = MediaCodec.BufferInfo()
    private var isRecording = false

    @Throws(IOException::class)
    fun prepare(outputFile: File, width: Int = 1920, height: Int = 1080) {
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height)
        
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
        format.setInteger(MediaFormat.KEY_BIT_RATE, 10_000_000) // 10 Mbps Proxy
        format.setInteger(MediaFormat.KEY_FRAME_RATE, 30) // Target 30fps (should match capture)
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)

        mediaCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        mediaCodec?.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        
        inputSurface = mediaCodec?.createInputSurface()
        mediaCodec?.start()

        mediaMuxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    }
    
    fun getInputSurface(): Surface? = inputSurface

    fun start() {
        isRecording = true
        // Drain loop should be running in a separate thread/coroutine
        Thread { drainEncoder() }.start()
    }

    private fun drainEncoder() {
        val codec = mediaCodec ?: return
        
        while (isRecording) {
            val outputBufferIndex = codec.dequeueOutputBuffer(bufferInfo, 10000)
            
            if (outputBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (isMuxerStarted) throw RuntimeException("Format changed twice")
                val newFormat = codec.outputFormat
                trackIndex = mediaMuxer?.addTrack(newFormat) ?: -1
                mediaMuxer?.start()
                isMuxerStarted = true
            } else if (outputBufferIndex >= 0) {
                val encodedData = codec.getOutputBuffer(outputBufferIndex) ?: continue
                
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                    bufferInfo.size = 0
                }
                
                if (bufferInfo.size != 0) {
                    if (!isMuxerStarted) {
                         // Wait or drop? Usually config happens first.
                        throw RuntimeException("Muxer hasn't started")
                    }
                    encodedData.position(bufferInfo.offset)
                    encodedData.limit(bufferInfo.offset + bufferInfo.size)
                    mediaMuxer?.writeSampleData(trackIndex, encodedData, bufferInfo)
                }
                
                codec.releaseOutputBuffer(outputBufferIndex, false)
                
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    break
                }
            } else if (outputBufferIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
                // Wait
                try { Thread.sleep(10) } catch (e: InterruptedException) {}
            }
        }
    }

    fun stop() {
        isRecording = false
        try {
             mediaCodec?.signalEndOfInputStream()
             // Give it a moment to drain EOS? 
             // In simple impl, we might effectively join the thread logic here
             Thread.sleep(500)
        } catch (e: Exception) {}
        
        release()
    }

    private fun release() {
        try {
            mediaCodec?.stop()
            mediaCodec?.release()
            if (isMuxerStarted) {
                mediaMuxer?.stop()
                mediaMuxer?.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mediaCodec = null
        mediaMuxer = null
        inputSurface = null
    }
}
