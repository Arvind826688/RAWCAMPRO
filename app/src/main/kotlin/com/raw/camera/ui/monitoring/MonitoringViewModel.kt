package com.raw.camera.ui.monitoring

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MonitoringViewModel : ViewModel() {
    
    data class PerformanceMetrics(
        val fps: Float = 0f,
        val bitrateMbps: Int = 0,
        val memoryUsedMb: Long = 0,
        val temperatureC: Int = 0,
        val framesEncoded: Int = 0,
        val fileSizeMb: Float = 0f,
        val bufferUtilization: Int = 0
    )
    
    private val _metrics = MutableLiveData<PerformanceMetrics>(PerformanceMetrics())
    val metrics: LiveData<PerformanceMetrics> = _metrics
    
    fun updateMetrics(newMetrics: PerformanceMetrics) {
        _metrics.postValue(newMetrics)
    }
}
