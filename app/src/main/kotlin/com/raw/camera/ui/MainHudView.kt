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
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Ultra-Advanced Camera HUD with professional stacked bottom toolbar layout.
 * Fixed layout to prevent overlapping.
 */
class MainHudView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val TOP_BAR_HEIGHT = 48
        private const val TOOLBAR_HEIGHT = 52
        private const val CORE_TOOLBAR_HEIGHT = 80
        private const val BUTTON_SIZE = 40
        private const val SHUTTER_SIZE = 68
        
        private const val COLOR_BG = "#E6000000"
        private const val COLOR_BG_LIGHTER = "#CC1A1A1A"
        private const val COLOR_ACCENT = "#FF5722"
        private const val COLOR_SECONDARY = "#00BCD4"
        private const val COLOR_TEXT = "#FFFFFF"
        private const val COLOR_TEXT_DIM = "#888888"
        private const val COLOR_RECORDING = "#FF3B3B"
        private const val COLOR_SUCCESS = "#4CAF50"
        private const val COLOR_WARNING = "#FFC107"
    }

    interface Listener {
        fun onShutterClicked()
        fun onSettingsClicked()
        fun onControlsClicked()
        fun onFlashToggleClicked()
        fun onSwitchCameraClicked()
        fun onGalleryClicked()
    }

    var listener: Listener? = null
    val modeSelector: ModeSelectorView
    
    private val txtResolution: TextView
    private val txtFps: TextView
    private val txtCodec: TextView
    private val txtBattery: TextView
    private val txtStorage: TextView
    private val btnShutter: View
    
    private val updateHandler = Handler(Looper.getMainLooper())
    private var isUpdating = false

    init {
        // ============ TOP STATUS BAR ============
        val topBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply { setColor(Color.parseColor(COLOR_BG)) }
            setPadding(dp(12), dp(4), dp(12), dp(4))
        }
        addView(topBar, LayoutParams(LayoutParams.MATCH_PARENT, dp(TOP_BAR_HEIGHT)).apply {
            gravity = Gravity.TOP
        })
        
        val txtMode = createBadge("PRO", COLOR_ACCENT)
        topBar.addView(txtMode)
        
        txtResolution = createBadge("4K", COLOR_SECONDARY)
        topBar.addView(txtResolution)
        
        txtFps = createBadge("30", COLOR_SECONDARY)
        topBar.addView(txtFps)
        
        txtCodec = createBadge("HEVC", "#9C27B0")
        topBar.addView(txtCodec)
        
        topBar.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        
        txtBattery = createBadge("🔋100%", COLOR_SUCCESS)
        topBar.addView(txtBattery)
        
        txtStorage = createBadge("💾--GB", COLOR_TEXT)
        topBar.addView(txtStorage)
        
        val btnSettings = TextView(context).apply {
            text = "⚙️"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(4), dp(8), dp(4))
            setOnClickListener { listener?.onSettingsClicked() }
        }
        topBar.addView(btnSettings)

        // ============ BOTTOM STACK CONTAINER ============
        val bottomStack = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        addView(bottomStack, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.BOTTOM
        })

        // Divider line
        bottomStack.addView(View(context).apply {
            setBackgroundColor(Color.parseColor("#333333"))
        }, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(1)))

        // -------- LAYER 3: Advanced Tools --------
        val layer3Container = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = OVER_SCROLL_NEVER
            setBackgroundColor(Color.parseColor(COLOR_BG_LIGHTER))
        }
        val layer3 = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }
        layer3Container.addView(layer3)
        bottomStack.addView(layer3Container, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(TOOLBAR_HEIGHT)))
        
        addTool(layer3, "🎵Audio", COLOR_TEXT_DIM) {}
        addTool(layer3, "🎨LUT", COLOR_TEXT_DIM) {}
        addTool(layer3, "📹Gimbal", COLOR_TEXT_DIM) {}
        addTool(layer3, "💾Encode", COLOR_TEXT_DIM) {}
        addTool(layer3, "⭐Preset", COLOR_TEXT_DIM) {}
        addTool(layer3, "📋Meta", COLOR_TEXT_DIM) {}

        // -------- LAYER 2: Creative Controls --------
        val layer2Container = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = OVER_SCROLL_NEVER
            setBackgroundColor(Color.parseColor(COLOR_BG))
        }
        val layer2 = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }
        layer2Container.addView(layer2)
        bottomStack.addView(layer2Container, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(TOOLBAR_HEIGHT)))
        
        addTool(layer2, "ISO", COLOR_ACCENT) {}
        addTool(layer2, "SS", COLOR_ACCENT) {}
        addTool(layer2, "WB", COLOR_ACCENT) {}
        addTool(layer2, "EV", COLOR_ACCENT) {}
        addTool(layer2, "Peak", COLOR_SECONDARY) {}
        addTool(layer2, "Zebra", COLOR_SECONDARY) {}
        addTool(layer2, "Stab", COLOR_SECONDARY) {}
        addTool(layer2, "⚡Flash", COLOR_WARNING) { listener?.onFlashToggleClicked() }

        // -------- LAYER 1: Core Shooting (fixed, not scrollable) --------
        val layer1 = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor(COLOR_BG))
            setPadding(dp(16), dp(8), dp(16), dp(20))
        }
        bottomStack.addView(layer1, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(CORE_TOOLBAR_HEIGHT)))

        // Gallery
        val btnGallery = createCoreBtn("🖼️\nGallery") { listener?.onGalleryClicked() }
        layer1.addView(btnGallery)
        
        // Mode selector
        modeSelector = ModeSelectorView(context)
        layer1.addView(modeSelector, LinearLayout.LayoutParams(0, dp(40), 1f).apply {
            marginStart = dp(12)
            marginEnd = dp(12)
        })

        // Shutter
        val shutterFrame = FrameLayout(context)
        layer1.addView(shutterFrame, LinearLayout.LayoutParams(dp(SHUTTER_SIZE + 8), dp(SHUTTER_SIZE + 8)))
        
        val ring = View(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), Color.WHITE)
                setColor(Color.TRANSPARENT)
            }
        }
        shutterFrame.addView(ring, LayoutParams(dp(SHUTTER_SIZE + 6), dp(SHUTTER_SIZE + 6)).apply {
            gravity = Gravity.CENTER
        })
        
        btnShutter = View(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
            }
            setOnClickListener {
                animateShutter()
                listener?.onShutterClicked()
            }
        }
        shutterFrame.addView(btnShutter, LayoutParams(dp(SHUTTER_SIZE), dp(SHUTTER_SIZE)).apply {
            gravity = Gravity.CENTER
        })

        // Flip camera
        val btnFlip = createCoreBtn("🔄\nFlip") { listener?.onSwitchCameraClicked() }
        layer1.addView(btnFlip)
    }
    
    private fun createBadge(text: String, color: String): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = 10f
            setTextColor(Color.parseColor(color))
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(8), dp(2), dp(8), dp(2))
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                cornerRadius = dp(6).toFloat()
                setColor(Color.parseColor("#222222"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = dp(4) }
        }
    }
    
    private fun addTool(parent: LinearLayout, label: String, color: String, onClick: () -> Unit) {
        parent.addView(TextView(context).apply {
            text = label
            textSize = 11f
            setTextColor(Color.parseColor(color))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            minWidth = dp(52)
            minHeight = dp(BUTTON_SIZE)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dp(6).toFloat()
                setColor(Color.parseColor("#2A2A2A"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(BUTTON_SIZE)
            ).apply { marginEnd = dp(6) }
            setOnClickListener { onClick() }
        })
    }
    
    private fun createCoreBtn(text: String, onClick: () -> Unit): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = 10f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            minWidth = dp(56)
            setOnClickListener { onClick() }
        }
    }
    
    private fun dp(v: Int): Int = (v * context.resources.displayMetrics.density).toInt()
    
    fun setFlashState(isOn: Boolean) {}
    
    fun animateShutter() {
        btnShutter.animate().scaleX(0.85f).scaleY(0.85f).setDuration(80)
            .withEndAction {
                btnShutter.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }.start()
    }

    fun setShutterLook(isVideo: Boolean, isRecording: Boolean) {
        val bg = btnShutter.background as GradientDrawable
        if (isVideo) {
            bg.setColor(Color.parseColor(COLOR_RECORDING))
            bg.cornerRadius = if (isRecording) dp(10).toFloat() else dp(SHUTTER_SIZE / 2).toFloat()
        } else {
            bg.setColor(Color.WHITE)
            bg.cornerRadius = dp(SHUTTER_SIZE / 2).toFloat()
        }
    }
    
    fun startStatusUpdates() {
        if (isUpdating) return
        isUpdating = true
        updateStatus()
    }
    
    fun stopStatusUpdates() {
        isUpdating = false
        updateHandler.removeCallbacksAndMessages(null)
    }
    
    private fun updateStatus() {
        if (!isUpdating) return
        try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val pct = level * 100 / scale
            txtBattery.text = "🔋$pct%"
            txtBattery.setTextColor(Color.parseColor(when {
                pct < 15 -> COLOR_RECORDING
                pct < 30 -> COLOR_WARNING
                else -> COLOR_SUCCESS
            }))
        } catch (e: Exception) {}
        
        try {
            val path = context.getExternalFilesDir(null)?.absolutePath ?: return
            val stat = StatFs(path)
            val gb = stat.availableBlocksLong * stat.blockSizeLong / (1024L * 1024L * 1024L)
            txtStorage.text = "💾${gb}GB"
        } catch (e: Exception) {}
        
        updateHandler.postDelayed({ updateStatus() }, 3000)
    }
    
    fun updateResolution(res: String) { txtResolution.text = res }
    fun updateFps(fps: Int) { txtFps.text = fps.toString() }
    fun updateCodec(codec: String) { txtCodec.text = codec }
}
