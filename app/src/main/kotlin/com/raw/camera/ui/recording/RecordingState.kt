package com.raw.camera.ui.recording

import java.time.Duration

sealed class RecordingState {
    object Idle : RecordingState()
    object Starting : RecordingState()
    data class Recording(
        val startTime: Long,
        val duration: Duration,
        val fileSize: Long  // bytes
    ) : RecordingState()
    data class Stopping(val finalDuration: Duration) : RecordingState()
    data class Stopped(
        val outputFile: String,
        val duration: Duration,
        val fileSize: Long
    ) : RecordingState()
    data class Error(val message: String, val exception: Exception?) : RecordingState()
}
