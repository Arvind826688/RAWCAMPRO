package com.raw.camera.ui.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {

    companion object {
        val KEY_RESOLUTION = stringPreferencesKey("resolution")
        val KEY_BITRATE_MBPS = intPreferencesKey("bitrate_mbps")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_SHOW_OVERLAY = booleanPreferencesKey("show_overlay")
        val KEY_IS_FIRST_RUN = booleanPreferencesKey("is_first_run")
        
        // Defaults
        const val RES_1080P = "1920x1080"
        const val RES_4K = "3840x2160"
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
    }

    val resolutionFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[KEY_RESOLUTION] ?: RES_1080P }

    val bitrateFlow: Flow<Int> = context.dataStore.data
        .map { preferences -> preferences[KEY_BITRATE_MBPS] ?: 100 } // Default High

    val themeFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[KEY_THEME_MODE] ?: THEME_SYSTEM }
        
    val showOverlayFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[KEY_SHOW_OVERLAY] ?: true }

    val isFirstRunFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[KEY_IS_FIRST_RUN] ?: true }

    suspend fun setResolution(res: String) {
        context.dataStore.edit { it[KEY_RESOLUTION] = res }
    }

    suspend fun setBitrate(mbps: Int) {
        context.dataStore.edit { it[KEY_BITRATE_MBPS] = mbps }
    }

    suspend fun setTheme(mode: String) {
        context.dataStore.edit { it[KEY_THEME_MODE] = mode }
    }
    
    suspend fun setShowOverlay(show: Boolean) {
        context.dataStore.edit { it[KEY_SHOW_OVERLAY] = show }
    }

    suspend fun setFirstRunCompleted() {
        context.dataStore.edit { it[KEY_IS_FIRST_RUN] = false }
    }
}
