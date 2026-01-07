package com.raw.camera.encoding

/**
 * Interface for capture and encoding control.
 * Provides abstraction over the CaptureSessionManager and MediaCodecManager.
 */
interface CaptureAndEncodeController {
    /**
     * Starts video capture to the specified output path.
     * @param outputPath Path where the video file will be saved.
     * @return true if capture started successfully, false otherwise.
     */
    suspend fun startCapture(outputPath: String): Boolean
    
    /**
     * Stops the current video capture.
     */
    suspend fun stopCapture()
    
    /**
     * Gets the current output file path.
     * @return The path to the current or most recent recording.
     */
    fun getOutputPath(): String
    
    /**
     * Checks if currently recording.
     * @return true if recording is in progress.
     */
    fun isRecording(): Boolean
}
