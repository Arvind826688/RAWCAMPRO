package com.raw.camera.ui

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.util.AttributeSet
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Premium status indicators bar with beautiful pill-shaped badges.
 * Auto-updates every 2 seconds.
 */
class StatusIndicatorsBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val COLOR_GLASS = "#99000000"
        private const val COLOR_SUCCESS = "#22C55E"
        private const val COLOR_WARNING = "#F59E0B"
        private const val COLOR_ERROR = "#EF4444"
        private const val COLOR_ACCENT = "#FF6B35"
        private const val COLOR_SECONDARY = "#00D4FF"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var isUpdating = false
    
    private val resolutionBadge: TextView
    private val fpsBadge: TextView
    private val codecBadge: TextView
    private val batteryBadge: TextView
    private val storageBadge: TextView
    private val thermalsBadge: TextView
    
    private var currentResolution = "4K"
    private var currentFps = 30
    private var currentCodec = "H.265"
    private var thermalState = "OK"

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 20f
            setColor(Color.parseColor(COLOR_GLASS))
        }
        elevation = 6f
        setPadding(12, 8, 12, 8)
        
        // Resolution Badge
        resolutionBadge = createBadge("4K", COLOR_ACCENT)
        addView(resolutionBadge)
        
        // FPS Badge  
        fpsBadge = createBadge("30", COLOR_SECONDARY)
        addView(fpsBadge)
        
        // Codec Badge
        codecBadge = createBadge("HEVC", "#A855F7")
        addView(codecBadge)
        
        // Separator
        addView(createDot())
        
        // Battery Badge
        batteryBadge = createBadge("🔋 100%", COLOR_SUCCESS)
        addView(batteryBadge)
        
        // Storage Badge
        storageBadge = createBadge("💾 --GB", "#FFFFFF")
        addView(storageBadge)
        
        // Thermals Badge
        thermalsBadge = createBadge("🌡️", COLOR_SUCCESS)
        addView(thermalsBadge)
    }
    
    private fun createBadge(text: String, color: String): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = 10f
            setTextColor(Color.parseColor(color))
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 4, 12, 4)
            gravity = Gravity.CENTER
            
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 12f
                setColor(Color.parseColor("#1A1A1A"))
                setStroke(1, Color.parseColor(color).let { 
                    Color.argb(60, Color.red(it), Color.green(it), Color.blue(it))
                })
            }
            
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginEnd = 6
            }
        }
    }
    
    private fun createDot(): TextView {
        return TextView(context).apply {
            text = "•"
            textSize = 8f
            setTextColor(Color.parseColor("#444444"))
            setPadding(4, 0, 8, 0)
        }
    }
    
    fun startUpdating() {
        if (isUpdating) return
        isUpdating = true
        updateLoop()
    }
    
    fun stopUpdating() {
        isUpdating = false
        handler.removeCallbacksAndMessages(null)
    }
    
    private fun updateLoop() {
        if (!isUpdating) return
        
        updateBattery()
        updateStorage()
        updateThermals()
        
        handler.postDelayed({ updateLoop() }, 2000)
    }
    
    private fun updateBattery() {
        try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            
            val percentage = if (level >= 0 && scale > 0) (level * 100 / scale) else 100
            
            val color = when {
                percentage < 15 -> COLOR_ERROR
                percentage < 30 -> COLOR_WARNING
                else -> COLOR_SUCCESS
            }
            
            batteryBadge.text = "🔋 $percentage%"
            updateBadgeColor(batteryBadge, color)
        } catch (e: Exception) {
            batteryBadge.text = "🔋 --"
        }
    }
    
    private fun updateStorage() {
        try {
            val path = context.getExternalFilesDir(null)?.absolutePath ?: return
            val stat = StatFs(path)
            val availableGB = stat.availableBlocksLong * stat.blockSizeLong / (1024L * 1024L * 1024L)
            
            val color = when {
                availableGB < 1 -> COLOR_ERROR
                availableGB < 5 -> COLOR_WARNING
                else -> "#FFFFFF"
            }
            
            storageBadge.text = "💾 ${availableGB}GB"
            updateBadgeColor(storageBadge, color)
        } catch (e: Exception) {
            storageBadge.text = "💾 --"
        }
    }
    
    private fun updateThermals() {
        val color = when (thermalState) {
            "HOT" -> COLOR_ERROR
            "WARM" -> COLOR_WARNING
            else -> COLOR_SUCCESS
        }
        updateBadgeColor(thermalsBadge, color)
    }
    
    private fun updateBadgeColor(badge: TextView, colorHex: String) {
        badge.setTextColor(Color.parseColor(colorHex))
        val color = Color.parseColor(colorHex)
        badge.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f
            setColor(Color.parseColor("#1A1A1A"))
            setStroke(1, Color.argb(60, Color.red(color), Color.green(color), Color.blue(color)))
        }
    }
    
    fun setResolution(resolution: String) {
        currentResolution = resolution
        resolutionBadge.text = resolution
    }
    
    fun setFps(fps: Int) {
        currentFps = fps
        fpsBadge.text = fps.toString()
    }
    
    fun setCodec(codec: String) {
        currentCodec = codec
        codecBadge.text = codec
    }
    
    fun setThermalState(state: String) {
        thermalState = state
        updateThermals()
    }
}
