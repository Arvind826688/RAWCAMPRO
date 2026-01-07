package com.raw.camera.ui.preview

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PreviewViewModel : ViewModel() {

    data class PreviewMetrics(
        val fps: Float = 0f,
        val iso: Int = 0,
        val shutterSpeed: String = "Auto",
        val isRecording: Boolean = false,
        val recordingDuration: String = "00:00:00"
    )

    private val _metrics = MutableLiveData<PreviewMetrics>(PreviewMetrics())
    val metrics: LiveData<PreviewMetrics> = _metrics

    fun updateMetrics(fps: Float, iso: Int, shutter: String) {
        val current = _metrics.value ?: PreviewMetrics()
        _metrics.postValue(current.copy(fps = fps, iso = iso, shutterSpeed = shutter))
    }
    
    fun setRecordingState(isRecording: Boolean) {
        val current = _metrics.value ?: PreviewMetrics()
        _metrics.postValue(current.copy(isRecording = isRecording))
    }
}
