package com.raw.camera.ui.theme

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class ThemeManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("app_theme", Context.MODE_PRIVATE)
    
    enum class ThemeMode {
        LIGHT, DARK, AUTO
    }
    
    enum class ColorScheme {
        TEAL, BLUE, PURPLE, GREEN
    }

    var themeMode: ThemeMode
        get() {
            val value = prefs.getString("theme_mode", "AUTO") ?: "AUTO"
            return try {
                ThemeMode.valueOf(value)
            } catch (e: Exception) {
                ThemeMode.AUTO
            }
        }
        set(value) {
            prefs.edit().putString("theme_mode", value.name).apply()
            applyTheme(value)
        }
    
    var colorScheme: ColorScheme
        get() {
            val value = prefs.getString("color_scheme", "TEAL") ?: "TEAL"
            return try {
                ColorScheme.valueOf(value)
            } catch (e: Exception) {
                ColorScheme.TEAL
            }
        }
        set(value) {
            prefs.edit().putString("color_scheme", value.name).apply()
        }
    
    fun applyTheme(mode: ThemeMode) {
        when (mode) {
            ThemeMode.LIGHT -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            ThemeMode.DARK -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            ThemeMode.AUTO -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
    
    // Call this on app startup
    fun initTheme() {
        applyTheme(themeMode)
    }
}
