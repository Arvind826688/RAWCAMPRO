package com.raw.camera.capture

import android.util.Log

enum class CaptureState {
    IDLE,                   // No camera
    CAMERA_OPENED,          // Camera ready
    PREVIEW_RUNNING,        // Live preview active
    CAPTURING,              // Recording RAW
    ERROR,                  // Error state
    CLOSING                 // Cleanup in progress
}

class CaptureEventLogger {
    private val TAG = "CaptureEventLogger"

    fun logStateChange(from: CaptureState, to: CaptureState) {
        Log.i(TAG, "State transition: $from -> $to")
    }

    fun logError(exception: Exception, state: CaptureState) {
        Log.e(TAG, "Error in state $state: ${exception.message}", exception)
    }

    fun logFrameMetrics(fps: Double, jitter: Double) {
        Log.d(TAG, "Metrics - FPS: %.2f, Jitter: %.2f%%".format(fps, jitter))
    }
}

class CaptureController(
    private val eventLogger: CaptureEventLogger = CaptureEventLogger()
) {
    private var currentState = CaptureState.IDLE

    fun transitionTo(newState: CaptureState) {
        if (isValidTransition(currentState, newState)) {
            eventLogger.logStateChange(currentState, newState)
            currentState = newState
        } else {
            Log.w("CaptureController", "Invalid transition: $currentState -> $newState")
        }
    }
    
    fun getState(): CaptureState = currentState
    
    fun notifyError(e: Exception) {
        eventLogger.logError(e, currentState)
        transitionTo(CaptureState.ERROR)
        // Trigger recovery logic here (Phase 3+)
    }

    private fun isValidTransition(from: CaptureState, to: CaptureState): Boolean {
        // Simplified state machine validation
        if (to == CaptureState.ERROR) return true
        if (to == CaptureState.IDLE) return true // Always allow reset
        
        return when (from) {
            CaptureState.IDLE -> to == CaptureState.CAMERA_OPENED
            CaptureState.CAMERA_OPENED -> to == CaptureState.PREVIEW_RUNNING || to == CaptureState.CLOSING
            CaptureState.PREVIEW_RUNNING -> to == CaptureState.CAPTURING || to == CaptureState.CAMERA_OPENED || to == CaptureState.CLOSING
            CaptureState.CAPTURING -> to == CaptureState.PREVIEW_RUNNING || to == CaptureState.CLOSING
            CaptureState.ERROR -> to == CaptureState.IDLE || to == CaptureState.CLOSING
            CaptureState.CLOSING -> to == CaptureState.IDLE
        }
    }
}
