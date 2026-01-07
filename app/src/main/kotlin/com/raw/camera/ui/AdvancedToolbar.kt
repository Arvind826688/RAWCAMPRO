package com.raw.camera.ui

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

/**
 * Premium right-side advanced toolbar with glassmorphism design.
 * Features Zoom, Stabilization, Audio, LUT, and Overlay toggles.
 */
class AdvancedToolbar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val COLOR_ACCENT = "#FF6B35"
        private const val COLOR_SECONDARY = "#00D4FF"
        private const val COLOR_GLASS = "#CC1A1A1A"
        private const val COLOR_BORDER = "#33FFFFFF"
        private const val COLOR_TEXT = "#FFFFFF"
        private const val COLOR_TEXT_DIM = "#888888"
    }

    interface Listener {
        fun onZoomChanged(zoomLevel: Float)
        fun onStabilizationToggled(enabled: Boolean)
        fun onAudioMeterToggled(enabled: Boolean)
        fun onLutToggled(enabled: Boolean)
        fun onHistogramToggled(enabled: Boolean)
        fun onZebraToggled(enabled: Boolean)
        fun onFocusPeakingToggled(enabled: Boolean)
        fun onGridToggled(enabled: Boolean)
    }

    var listener: Listener? = null
    
    private val controlsContainer: LinearLayout
    private var isExpanded = false
    private val toggleButton: TextView
    
    private var currentZoom = 1.0f
    private val toggleStates = mutableMapOf<String, Boolean>()

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        background = createGlassBackground()
        elevation = 12f
        
        setPadding(4, 16, 4, 16)
        
        // Toggle button with elegant animation icon
        toggleButton = TextView(context).apply {
            text = "▸"
            textSize = 16f
            setTextColor(Color.parseColor(COLOR_ACCENT))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(12, 24, 12, 24)
            setOnClickListener { toggleExpanded() }
        }
        addView(toggleButton, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        
        // Controls container with premium styling
        controlsContainer = LinearLayout(context).apply {
            orientation = VERTICAL
            visibility = View.GONE
            alpha = 0f
        }
        addView(controlsContainer)
        
        // Zoom slider at top
        addZoomControl()
        
        // Separator
        addSeparator()
        
        // Toggle buttons with icons
        addPremiumToggle("OIS", "📐", false) { listener?.onStabilizationToggled(it) }
        addPremiumToggle("Audio", "🔊", false) { listener?.onAudioMeterToggled(it) }
        addPremiumToggle("Histo", "📊", false) { listener?.onHistogramToggled(it) }
        addPremiumToggle("Zebra", "🦓", false) { listener?.onZebraToggled(it) }
        addPremiumToggle("Peak", "🎯", false) { listener?.onFocusPeakingToggled(it) }
        addPremiumToggle("Grid", "⊞", false) { listener?.onGridToggled(it) }
        addPremiumToggle("LUT", "🎨", false) { listener?.onLutToggled(it) }
    }
    
    private fun createGlassBackground(): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f
            setColor(Color.parseColor(COLOR_GLASS))
            setStroke(1, Color.parseColor(COLOR_BORDER))
        }
    }
    
    private fun addZoomControl() {
        val container = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(8, 16, 8, 16)
            gravity = Gravity.CENTER
        }
        
        val labelView = TextView(context).apply {
            text = "ZOOM"
            textSize = 9f
            setTextColor(Color.parseColor(COLOR_SECONDARY))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            letterSpacing = 0.1f
        }
        container.addView(labelView)
        
        val valueView = TextView(context).apply {
            text = "1.0×"
            textSize = 12f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        container.addView(valueView)
        
        val sliderContainer = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            layoutParams = LayoutParams(48, 120)
        }
        
        val seekBar = SeekBar(context).apply {
            max = 100
            progress = 0
            rotation = -90f
            
            progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(COLOR_SECONDARY))
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#333333"))
            
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    currentZoom = 1.0f + (progress / 10.0f)
                    valueView.text = String.format("%.1f×", currentZoom)
                    if (fromUser) listener?.onZoomChanged(currentZoom)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        sliderContainer.addView(seekBar, LayoutParams(120, 40))
        container.addView(sliderContainer)
        
        controlsContainer.addView(container)
    }
    
    private fun addSeparator() {
        val separator = View(context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 1).apply {
                topMargin = 8
                bottomMargin = 8
            }
            setBackgroundColor(Color.parseColor("#333333"))
        }
        controlsContainer.addView(separator)
    }
    
    private fun addPremiumToggle(label: String, icon: String, initialState: Boolean, onToggle: (Boolean) -> Unit) {
        toggleStates[label] = initialState
        
        val btn = TextView(context).apply {
            text = "$icon"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(14, 10, 14, 10)
            
            updateToggleStyle(this, initialState)
            
            setOnClickListener {
                val newState = !(toggleStates[label] ?: false)
                toggleStates[label] = newState
                updateToggleStyle(this, newState)
                onToggle(newState)
            }
            
            // Add tooltip-like label on long press
            setOnLongClickListener {
                // Could show a tooltip here
                true
            }
        }
        
        val container = LinearLayout(context).apply {
            orientation = VERTICAL
            gravity = Gravity.CENTER
            setPadding(4, 6, 4, 6)
        }
        container.addView(btn)
        
        // Small label below icon
        val labelView = TextView(context).apply {
            text = label
            textSize = 7f
            setTextColor(Color.parseColor(COLOR_TEXT_DIM))
            gravity = Gravity.CENTER
        }
        container.addView(labelView)
        
        controlsContainer.addView(container)
    }
    
    private fun updateToggleStyle(view: TextView, isActive: Boolean) {
        if (isActive) {
            view.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(COLOR_ACCENT))
            }
            view.alpha = 1f
        } else {
            view.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#2A2A2A"))
                setStroke(1, Color.parseColor("#444444"))
            }
            view.alpha = 0.7f
        }
    }
    
    private fun toggleExpanded() {
        isExpanded = !isExpanded
        
        if (isExpanded) {
            controlsContainer.visibility = View.VISIBLE
            ObjectAnimator.ofFloat(controlsContainer, "alpha", 0f, 1f).apply {
                duration = 200
                start()
            }
            ObjectAnimator.ofFloat(toggleButton, "rotation", 0f, 180f).apply {
                duration = 300
                interpolator = OvershootInterpolator()
                start()
            }
        } else {
            ObjectAnimator.ofFloat(controlsContainer, "alpha", 1f, 0f).apply {
                duration = 150
                start()
            }
            postDelayed({ controlsContainer.visibility = View.GONE }, 150)
            ObjectAnimator.ofFloat(toggleButton, "rotation", 180f, 0f).apply {
                duration = 300
                interpolator = OvershootInterpolator()
                start()
            }
        }
        
        toggleButton.text = if (isExpanded) "▸" else "◂"
    }
    
    fun setZoom(zoom: Float) {
        currentZoom = zoom
    }
}
