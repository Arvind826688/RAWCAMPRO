package com.raw.camera.ui.controls

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CameraControlsViewModel : ViewModel() {

    data class CameraSettings(
        val iso: Int = 100,
        val shutterSpeedVal: Float = -5f, // simplified slider value
        val focusDistance: Float = 10f,
        val whiteBalance: Int = 6500
    )

    private val _settings = MutableLiveData<CameraSettings>(CameraSettings())
    val settings: LiveData<CameraSettings> = _settings

    fun setISO(iso: Int) {
        val current = _settings.value ?: CameraSettings()
        _settings.value = current.copy(iso = iso)
    }

    fun setShutterSpeed(sliderValue: Float) {
        val current = _settings.value ?: CameraSettings()
        _settings.value = current.copy(shutterSpeedVal = sliderValue)
    }

    fun setFocusDistance(distance: Float) {
        val current = _settings.value ?: CameraSettings()
        _settings.value = current.copy(focusDistance = distance)
    }

    fun setWhiteBalance(kelvin: Int) {
        val current = _settings.value ?: CameraSettings()
        _settings.value = current.copy(whiteBalance = kelvin)
    }
}
