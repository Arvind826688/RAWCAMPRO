package com.raw.camera.utils

import android.content.Context
import android.content.SharedPreferences
import android.media.CamcorderProfile
import android.util.Log

/**
 * centralized provider for "Safe Defaults".
 * If a desired setting fails (e.g. 4K, HEVC), this class provides the fallback.
 */
class SafeContext(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "raw_cam_pro_prefs"
        private const val TAG = "SafeContext"
        
        // Keys
        const val KEY_RES = "pref_resolution"
        const val KEY_ENCODER = "pref_encoder"
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Gets the safe video profile. Tries high quality, falls back to 1080p.
     */
    fun getSafeProfile(cameraId: String): CamcorderProfile? {
        val idInt = try { cameraId.toInt() } catch(e:Exception) { 0 }
        
        return if (CamcorderProfile.hasProfile(idInt, CamcorderProfile.QUALITY_2160P)) {
            CamcorderProfile.get(idInt, CamcorderProfile.QUALITY_2160P)
        } else if (CamcorderProfile.hasProfile(idInt, CamcorderProfile.QUALITY_1080P)) {
            CamcorderProfile.get(idInt, CamcorderProfile.QUALITY_1080P)
        } else if (CamcorderProfile.hasProfile(idInt, CamcorderProfile.QUALITY_720P)) {
             CamcorderProfile.get(idInt, CamcorderProfile.QUALITY_720P)
        } else {
             CamcorderProfile.get(idInt, CamcorderProfile.QUALITY_HIGH)
        }
    }
    
    /**
     * Sets up a global crash handler to log the stack trace before death.
     */
    fun installCrashHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            Log.e(TAG, "FATAL CRASH DETECTED", e)
            
            // In a real app, write e.stackTrace to a file "crash.log"
            // For now, we rely on LogCollector to have captured logcat buffer if it was running.
            // But we can assume LogCollector might need explicit trigger here.
            
            // Propagate
            defaultHandler?.uncaughtException(t, e)
        }
    }
}
