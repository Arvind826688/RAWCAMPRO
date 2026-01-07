package com.raw.camera.ui

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * A user-friendly overlay to explain permissions before requesting them.
 * Crucial for avoiding "Don't ask again" blocks.
 */
class OnboardingOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    interface Listener {
        fun onGrantClicked()
        fun onSettingsClicked()
    }

    var listener: Listener? = null

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setBackgroundColor(Color.BLACK)
        setPadding(64, 64, 64, 64)
        alpha = 0.95f

        val title = TextView(context).apply {
            text = "Welcome to RawCamPro"
            textSize = 24f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        addView(title)

        val desc = TextView(context).apply {
            text = "To capture professional photos and videos, we need access to your Camera and Microphone.\n\n" +
                   "We do not collect data or upload your photos."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 64)
        }
        addView(desc)

        val btnGrant = Button(context).apply {
            text = "Grant Permissions"
            setOnClickListener { listener?.onGrantClicked() }
            setBackgroundColor(Color.WHITE)
            setTextColor(Color.BLACK)
        }
        addView(btnGrant, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        
        val btnSettings = Button(context).apply {
             text = "Open Settings" // Hidden by default, shown if permanently denied
             setOnClickListener { listener?.onSettingsClicked() }
             setBackgroundColor(Color.TRANSPARENT)
             setTextColor(Color.YELLOW)
             visibility = GONE
        }
        addView(btnSettings, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }
}
