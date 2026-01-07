package com.raw.camera.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Compact horizontal mode selector for bottom toolbar integration.
 */
class ModeSelectorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : HorizontalScrollView(context, attrs, defStyleAttr) {

    companion object {
        private const val COLOR_ACTIVE = "#FF5722"
        private const val COLOR_INACTIVE = "#888888"
    }

    enum class Mode(val label: String, val icon: String) {
        PHOTO("Photo", "📷"),
        VIDEO("Video", "🎬"),
        PRO_PHOTO("Pro", "📸"),
        PRO_VIDEO("ProVid", "🎥"),
        CINE("Cine", "🎞️"),
        SLOW_MO("SlowMo", "🐢"),
        TIMELAPSE("TLapse", "⏱️"),
        INTERVAL("Intvl", "⏰"),
        BURST("Burst", "⚡"),
        ASTRO("Astro", "🌟"),
        LONG_EXP("Long", "🌙"),
        OPENGATE("Open", "🖼️")
    }

    interface Listener {
        fun onModeSelected(mode: Mode)
    }

    var listener: Listener? = null
    var currentMode: Mode = Mode.PHOTO
        private set

    private val container: LinearLayout
    private val modeViews = mutableMapOf<Mode, TextView>()

    init {
        isHorizontalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER
        
        container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), 0, dp(4), 0)
        }
        addView(container)
        
        Mode.values().forEach { mode ->
            val tv = TextView(context).apply {
                text = "${mode.icon}"
                textSize = 16f
                setTextColor(Color.parseColor(COLOR_INACTIVE))
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(6), dp(12), dp(6))
                minWidth = dp(44)
                minHeight = dp(36)
                
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(18).toFloat()
                    setColor(Color.TRANSPARENT)
                }
                
                setOnClickListener { selectMode(mode) }
            }
            container.addView(tv, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(4)
            })
            modeViews[mode] = tv
        }
        
        post { selectMode(Mode.PHOTO) }
    }
    
    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()
    
    fun selectMode(mode: Mode) {
        val prev = currentMode
        currentMode = mode
        
        modeViews[prev]?.apply {
            setTextColor(Color.parseColor(COLOR_INACTIVE))
            (background as? GradientDrawable)?.setColor(Color.TRANSPARENT)
        }
        
        modeViews[mode]?.apply {
            setTextColor(Color.WHITE)
            (background as? GradientDrawable)?.setColor(Color.parseColor(COLOR_ACTIVE))
            
            // Scroll into view
            post {
                val scrollX = left - (this@ModeSelectorView.width / 2) + (width / 2)
                smoothScrollTo(scrollX.coerceAtLeast(0), 0)
            }
        }
        
        listener?.onModeSelected(mode)
    }
    
    fun isVideoMode(): Boolean = currentMode in listOf(
        Mode.VIDEO, Mode.PRO_VIDEO, Mode.CINE, Mode.SLOW_MO, Mode.TIMELAPSE, Mode.OPENGATE
    )
    
    fun isProMode(): Boolean = currentMode in listOf(
        Mode.PRO_PHOTO, Mode.PRO_VIDEO, Mode.CINE, Mode.ASTRO, Mode.LONG_EXP
    )
}
