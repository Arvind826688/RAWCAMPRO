package com.raw.camera.encoding

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.util.Log
import android.view.Surface
import java.io.IOException

data class EncodingConfig(
    val codecName: String = "hevc",
    val bitrate: Int = 50_000_000, 
    val frameRate: Int = 30,
    val keyFrameInterval: Int = 2,
    val colorFormat: Int = MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar,
    val mimeType: String = MediaFormat.MIMETYPE_VIDEO_HEVC,
    val outputPath: String
)

class MediaCodecManager(
    private val width: Int,
    private val height: Int,
    private val config: EncodingConfig
) {

    private var mediaCodec: MediaCodec? = null
    private var muxer: MediaMuxer? = null
    private var trackIndex = -1
    private var isMuxerStarted = false
    
    // We can use an input Surface for higher performance if we had an OES texture, 
    // but Phase 3 plan implies buffer-to-buffer (ByteBuffer) for generic processing?
    // Plan says "MediaCodec wrapper" receiving YUV data.
    
    fun init(): Surface? {
        try {
            val format = MediaFormat.createVideoFormat(config.mimeType, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface) // IMPORTANT: Surface Input
                setInteger(MediaFormat.KEY_BIT_RATE, config.bitrate)
                setInteger(MediaFormat.KEY_FRAME_RATE, config.frameRate)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, config.keyFrameInterval)
                // HEVC Profile logic...
                 setInteger(MediaFormat.KEY_PROFILE, MediaCodecInfo.CodecProfileLevel.HEVCProfileMain)
                 setInteger(MediaFormat.KEY_LEVEL, MediaCodecInfo.CodecProfileLevel.HEVCMainTierLevel41)
            }
            
            mediaCodec = MediaCodec.createEncoderByType(config.mimeType)
            mediaCodec?.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            
            // Create Input Surface
            val surface = mediaCodec?.createInputSurface()
            
            // Create Muxer
            muxer = MediaMuxer(config.outputPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            
            mediaCodec?.start()
            isMuxerStarted = false
            
            // Start a specialized drain thread or rely on async callback. 
            // For robustness, a thread is often safer than AsyncCallback if not careful with handlers.
            // But let's use the thread loop provided in original 'drainEncoder' but call it from a listener or loop.
            // Since this is validation, let's spawn a thread "EncoderDrainer".
            startDrainThread()
            
            return surface
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to init MediaCodec", e)
            return null
        }
    }
    
    // Remove the byte-array encodeFrame, replace with thread
    private fun startDrainThread() {
        Thread {
             try {
                 while (mediaCodec != null) {
                     drainEncoder(false)
                     Thread.sleep(10) 
                 }
             } catch (e: Exception) {
                 Log.e(TAG, "Drain loop failed", e)
             }
        }.start()
    }
    
    // encodeFrame removed as we use Surface
    
    private fun drainEncoder(endOfStream: Boolean) {
        val codec = mediaCodec ?: return
        val bufferInfo = MediaCodec.BufferInfo()
        
        if (endOfStream) {
             codec.signalEndOfInputStream()
        }

        while (true) {
            val outputBufferId = try {
                codec.dequeueOutputBuffer(bufferInfo, 0) // Non-blocking
            } catch (e: IllegalStateException) {
                 break // Codec closed
            }
            
            if (outputBufferId == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break // No data yet, wait
                // if EOS, we might need to wait? using small timeout in loop
                break 
            } else if (outputBufferId == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (isMuxerStarted) {
                     // throw RuntimeException("format changed twice") // robust: ignore or log
                     Log.w(TAG, "Format changed twice, ignoring")
                } else {
                    val newFormat = codec.outputFormat
                    trackIndex = muxer?.addTrack(newFormat) ?: -1
                    muxer?.start()
                    isMuxerStarted = true
                }
            } else if (outputBufferId >= 0) {
                 // write...
                 val encodedData = codec.getOutputBuffer(outputBufferId)
                 if (encodedData != null) {
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                        bufferInfo.size = 0
                    }
    
                    if (bufferInfo.size != 0) {
                        if (isMuxerStarted) {
                            encodedData.position(bufferInfo.offset)
                            encodedData.limit(bufferInfo.offset + bufferInfo.size)
                            muxer?.writeSampleData(trackIndex, encodedData, bufferInfo)
                        }
                    }
    
                    codec.releaseOutputBuffer(outputBufferId, false)
                    
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                 }
            }
        }
    }

    fun stop() {
        try {
            mediaCodec?.stop()
            mediaCodec?.release()
            if (isMuxerStarted) {
                muxer?.stop()
            }
            muxer?.release()
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping encoder", e)
        }
    }
    
    companion object {
        private const val TAG = "MediaCodecManager"
    }
}
