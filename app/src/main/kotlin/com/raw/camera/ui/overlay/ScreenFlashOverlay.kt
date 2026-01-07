package com.raw.camera.ui.overlay

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import android.view.WindowManager
import android.app.Activity

/**
 * Simulates a front-facing flash by turning the screen white at max brightness.
 */
class ScreenFlashOverlay @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    init {
        setBackgroundColor(Color.WHITE)
        visibility = GONE // Default hidden
    }

    fun enable(enable: Boolean, activity: Activity) {
        if (enable) {
            visibility = VISIBLE
            // Maximize screen brightness
            val lp = activity.window.attributes
            lp.screenBrightness = 1.0f // Max
            activity.window.attributes = lp
        } else {
            visibility = GONE
            // Restore brightness
            val lp = activity.window.attributes
            lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            activity.window.attributes = lp
        }
    }
}
