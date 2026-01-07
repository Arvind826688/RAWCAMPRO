package com.raw.camera.ui

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

/**
 * Overlay view to display real-time technical stats.
 * Useful for debugging field issues (FPS drops, Codec stalls).
 */
class DebugStatsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val statsText: TextView

    init {
        orientation = VERTICAL
        setBackgroundColor(Color.parseColor("#80000000")) // Semi-transparent overlay
        setPadding(16, 16, 16, 16)

        statsText = TextView(context).apply {
            setTextColor(Color.GREEN) // Matrix style
            textSize = 12f
            setLineSpacing(0f, 1.2f)
            typeface = android.graphics.Typeface.MONOSPACE
        }
        addView(statsText)
    }

    fun updateStats(
        cameraId: String,
        resolution: String,
        fps: Double,
        drops: Int,
        codec: String,
        bitrateMbps: Double
    ) {
        val sb = StringBuilder()
        sb.append(String.format(Locale.US, "CAM ID: %s\n", cameraId))
        sb.append(String.format(Locale.US, "RES   : %s\n", resolution))
        sb.append(String.format(Locale.US, "FPS   : %.2f\n", fps))
        sb.append(String.format(Locale.US, "DROPS : %d\n", drops))
        sb.append(String.format(Locale.US, "CODEC : %s\n", codec))
        sb.append(String.format(Locale.US, "BITR  : %.1f Mbps\n", bitrateMbps))
        
        post {
            statsText.text = sb.toString()
        }
    }
}
