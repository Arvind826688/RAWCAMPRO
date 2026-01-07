package com.raw.camera.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsManager = SettingsManager(application)

    val resolution: StateFlow<String> = settingsManager.resolutionFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, SettingsManager.RES_1080P)

    val bitrate: StateFlow<Int> = settingsManager.bitrateFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, 100)
        
    val themeMode: StateFlow<String> = settingsManager.themeFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, SettingsManager.THEME_SYSTEM)

    fun updateResolution(res: String) {
        viewModelScope.launch { settingsManager.setResolution(res) }
    }

    fun updateBitrate(mbps: Int) {
        viewModelScope.launch { settingsManager.setBitrate(mbps) }
    }

    fun updateTheme(mode: String) {
        viewModelScope.launch { settingsManager.setTheme(mode) }
    }
}
