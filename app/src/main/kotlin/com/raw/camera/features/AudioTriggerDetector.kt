package com.raw.camera.features

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Detects loud noises (e.g. Claps) to trigger actions.
 */
class AudioTriggerDetector(
    private val onTrigger: () -> Unit
) {
    private var job: Job? = null
    private val sampleRate = 44100
    private val bufferSize = AudioRecord.getMinBufferSize(
        sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
    )
    
    // Threshold for detection (Amplitude)
    // Needs tuning. Short loud spike.
    private val amplitudeThreshold = 20000 // 16-bit max is 32767
    private var lastTriggerTime = 0L

    @SuppressLint("MissingPermission")
    fun start(scope: CoroutineScope) {
        stop()
        job = scope.launch(Dispatchers.IO) {
            val audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )
            
            if (audioRecord.state != AudioRecord.STATE_INITIALIZED) return@launch
            
            val buffer = ShortArray(bufferSize)
            audioRecord.startRecording()
            
            while (isActive) {
                val readCount = audioRecord.read(buffer, 0, bufferSize)
                if (readCount > 0) {
                    // Analyze for peak
                    var maxAmp = 0
                    for (i in 0 until readCount) {
                        val amp = abs(buffer[i].toInt())
                        if (amp > maxAmp) maxAmp = amp
                    }
                    
                    if (maxAmp > amplitudeThreshold) {
                        val now = System.currentTimeMillis()
                        if (now - lastTriggerTime > 1000) { // Debounce 1s
                            lastTriggerTime = now
                            onTrigger()
                        }
                    }
                }
            }
            
            audioRecord.stop()
            audioRecord.release()
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
