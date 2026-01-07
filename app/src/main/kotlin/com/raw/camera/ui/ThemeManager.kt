package com.raw.camera.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import com.raw.camera.R

/**
 * Manages the application's theme (Light, Dark, Red/Astronomy).
 * Persists user preference and applies the theme.
 */
object ThemeManager {

    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    enum class AppTheme(val mode: Int) {
        SYSTEM(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
        LIGHT(AppCompatDelegate.MODE_NIGHT_NO),
        DARK(AppCompatDelegate.MODE_NIGHT_YES),
        RED(AppCompatDelegate.MODE_NIGHT_YES) // Red is fundamentally a dark mode, but with specific resource overrides
    }
    
    // Logic for "Red Mode" is special because it requires changing the actual Theme resource, 
    // not just the Night Mode flag.
    // Standard Day/Night handled by AppCompatDelegate.
    
    fun applyTheme(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val modeName = prefs.getString(KEY_THEME_MODE, AppTheme.SYSTEM.name)
        val theme = runCatching { AppTheme.valueOf(modeName ?: AppTheme.SYSTEM.name) }.getOrDefault(AppTheme.SYSTEM)
        
        // Ensure Night Mode flag is set correct
        AppCompatDelegate.setDefaultNightMode(theme.mode)
        
        // For Red mode, we might need to set a specific theme resource in the Activity's onCreate
        // This helper just sets the global delegate. 
        // Activity must check `ThemeManager.isRedMode(context)` and call `setTheme(R.style.Theme_RawCamPro_Red)` 
        // before `super.onCreate()`.
    }

    fun setTheme(context: Context, theme: AppTheme) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME_MODE, theme.name).apply()
        
        AppCompatDelegate.setDefaultNightMode(theme.mode)
    }

    fun isRedMode(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val modeName = prefs.getString(KEY_THEME_MODE, AppTheme.SYSTEM.name)
        return modeName == AppTheme.RED.name
    }

    fun getCurrentTheme(context: Context): AppTheme {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val modeName = prefs.getString(KEY_THEME_MODE, AppTheme.SYSTEM.name)
        return runCatching { AppTheme.valueOf(modeName ?: AppTheme.SYSTEM.name) }.getOrDefault(AppTheme.SYSTEM)
    }
}
