package com.raw.camera.ui.recording

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.*
import com.raw.camera.encoding.CaptureAndEncodeController
import java.io.File
import java.time.Duration

class RecordingController(
    private val context: Context,
    private val captureController: CaptureAndEncodeController
) {
    
    private val _recordingState = MutableLiveData<RecordingState>(RecordingState.Idle)
    val recordingState: LiveData<RecordingState> = _recordingState
    
    private var recordingJob: Job? = null
    private var durationUpdateJob: Job? = null
    private var startTime: Long = 0
    
    suspend fun startRecording(outputPath: String): Boolean = withContext(Dispatchers.Main) {
        if (_recordingState.value !is RecordingState.Idle) {
            return@withContext false
        }
        
        _recordingState.value = RecordingState.Starting
        
        return@withContext try {
            startTime = System.currentTimeMillis()
            
            val started = captureController.startCapture(outputPath)
            if (!started) {
                _recordingState.value = RecordingState.Error(
                    "Failed to start capture",
                    null
                )
                false
            } else {
                _recordingState.value = RecordingState.Recording(
                    startTime = startTime,
                    duration = Duration.ZERO,
                    fileSize = 0
                )
                startDurationUpdates(outputPath)
                true
            }
        } catch (e: Exception) {
            _recordingState.value = RecordingState.Error(
                "Error starting recording: ${e.message}",
                e
            )
            false
        }
    }
    
    suspend fun stopRecording(): Boolean = withContext(Dispatchers.Main) {
        val current = _recordingState.value
        if (current !is RecordingState.Recording) {
            return@withContext false
        }
        
        _recordingState.value = RecordingState.Stopping(
            finalDuration = Duration.ofMillis(
                System.currentTimeMillis() - startTime
            )
        )
        
        return@withContext try {
            captureController.stopCapture()
            
            val duration = Duration.ofMillis(
                System.currentTimeMillis() - startTime
            )
            val fileSize = try {
                 File(captureController.getOutputPath()).length()
            } catch (e: Exception) { 0L }
            
            durationUpdateJob?.cancel()
            
            _recordingState.value = RecordingState.Stopped(
                outputFile = captureController.getOutputPath(),
                duration = duration,
                fileSize = fileSize
            )
            
            true
        } catch (e: Exception) {
            _recordingState.value = RecordingState.Error(
                "Error stopping recording: ${e.message}",
                e
            )
            false
        }
    }
    
    private fun startDurationUpdates(outputPath: String) {
        durationUpdateJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                val current = _recordingState.value
                if (current is RecordingState.Recording) {
                    val now = System.currentTimeMillis()
                    val duration = Duration.ofMillis(now - startTime)
                    
                    // Move Disk I/O to background
                    val fileSize = withContext(Dispatchers.IO) {
                        try {
                            File(outputPath).length()
                        } catch (e: Exception) {
                            0L
                        }
                    }
                    
                    _recordingState.value = current.copy(
                        duration = duration,
                        fileSize = fileSize
                    )
                }
                delay(100)  // Update every 100ms
            }
        }
    }
}
