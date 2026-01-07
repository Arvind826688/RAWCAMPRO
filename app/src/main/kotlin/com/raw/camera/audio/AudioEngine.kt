package com.raw.camera.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Manages audio capture and analysis.
 */
class AudioEngine {

    private val sampleRate = 48000
    private val channelConfig = AudioFormat.CHANNEL_IN_STEREO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat) * 2

    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    
    // DSP Config
    private var audioProcessorConfig: AudioProcessorConfig? = null

    
    // RMS Amplitude in dBFS
    private val _amplitudeDb = MutableStateFlow(-60.0)
    val amplitudeDb: StateFlow<Double> = _amplitudeDb.asStateFlow()

    private var isRecording = false

    @SuppressLint("MissingPermission") // Caller must handle permission
    fun startCapture(scope: CoroutineScope) {
        if (isRecording) return

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.CAMCORDER, // Or UNPROCESSED if API 24+ and supported
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                // Failed to init (permission denied or hardware busy)
                return
            }

            // Apply DSP
             audioProcessorConfig = AudioProcessorConfig(audioRecord!!.audioSessionId)
             audioProcessorConfig?.setNoiseSuppression(true)
             audioProcessorConfig?.setAutomaticGainControl(true)
             // Echo Cancellation usually false for camcorder unless separate playback
             
            audioRecord?.startRecording()
            isRecording = true

            recordingJob = scope.launch(Dispatchers.Default) {
                val buffer = ShortArray(bufferSize)
                while (isActive && isRecording) {
                    val readResult = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (readResult > 0) {
                        // 1. Calculate Metering
                        val db = calculateDb(buffer, readResult)
                        _amplitudeDb.value = db
                        
                        // 2. Pass data to Encoder (not implemented here, would go via callback)
                        // onAudioDataAvailable(buffer, readResult)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            isRecording = false
        }
    }

    fun stopCapture() {
        isRecording = false
        recordingJob?.cancel()
        try {
            audioRecord?.stop()
            audioProcessorConfig?.release()
            audioProcessorConfig = null
            audioRecord?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioRecord = null
    }

    private fun calculateDb(buffer: ShortArray, readSize: Int): Double {
        var sum = 0.0
        for (i in 0 until readSize) {
            val sample = buffer[i]
            sum += sample * sample
        }
        
        if (readSize == 0) return -60.0

        val rms = sqrt(sum / readSize)
        // 16-bit max amplitude is 32768
        // dBFS = 20 * log10(RMS / Max)
        val db = if (rms > 0) {
             20 * log10(rms / 32768.0)
        } else {
            -100.0
        }
        
        // Clamp to typical meter range
        return db.coerceIn(-60.0, 0.0)
    }
}
