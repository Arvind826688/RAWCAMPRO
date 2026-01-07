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
 * Premium left-side exposure toolbar with glassmorphism design.
 * Features ISO, Shutter, EV, WB, and Focus controls in a beautiful collapsible panel.
 */
class ExposureToolbar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val COLOR_ACCENT = "#FF6B35"
        private const val COLOR_GLASS = "#CC1A1A1A"
        private const val COLOR_BORDER = "#33FFFFFF"
        private const val COLOR_TEXT = "#FFFFFF"
        private const val COLOR_TEXT_DIM = "#888888"
        private const val COLOR_SLIDER = "#FF6B35"
    }

    interface Listener {
        fun onIsoChanged(iso: Int, isAuto: Boolean)
        fun onShutterChanged(shutterSpeed: Long, isAuto: Boolean)
        fun onEvChanged(ev: Float)
        fun onFocusChanged(distance: Float, isAuto: Boolean)
        fun onWhiteBalanceChanged(kelvin: Int, isAuto: Boolean)
    }

    var listener: Listener? = null
    
    private val controlsContainer: LinearLayout
    private var isExpanded = false
    private val toggleButton: TextView
    
    private var currentIso = 100
    private var currentShutter = 1000000L
    private var currentEv = 0f
    private var currentWbKelvin = 5500
    private var isIsoAuto = true
    private var isShutterAuto = true
    private var isFocusAuto = true
    private var isWbAuto = true

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        background = createGlassBackground()
        elevation = 12f
        
        setPadding(4, 16, 4, 16)
        
        // Toggle button with elegant animation icon
        toggleButton = TextView(context).apply {
            text = "◂"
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
        
        // Add premium exposure controls
        addPremiumControl("ISO", "100", 50, 3200, 100) { value ->
            currentIso = value
            isIsoAuto = false
            listener?.onIsoChanged(value, false)
        }
        
        addPremiumControl("SS", "1/1000", 1, 8000, 1000) { value ->
            currentShutter = if (value > 0) 1_000_000_000L / value else 1_000_000_000L
            isShutterAuto = false
            listener?.onShutterChanged(currentShutter, false)
        }
        
        addPremiumControl("EV", "0", -30, 30, 0) { value ->
            currentEv = value / 10f
            listener?.onEvChanged(currentEv)
        }
        
        addPremiumControl("WB", "5500K", 2500, 10000, 5500) { value ->
            currentWbKelvin = value
            isWbAuto = false
            listener?.onWhiteBalanceChanged(value, false)
        }
        
        addFocusControl()
    }
    
    private fun createGlassBackground(): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 24f
            setColor(Color.parseColor(COLOR_GLASS))
            setStroke(1, Color.parseColor(COLOR_BORDER))
        }
    }
    
    private fun addPremiumControl(
        label: String,
        defaultValue: String,
        min: Int,
        max: Int,
        initial: Int,
        onChange: (Int) -> Unit
    ) {
        val container = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(8, 16, 8, 16)
            gravity = Gravity.CENTER
        }
        
        // Label with accent color
        val labelView = TextView(context).apply {
            text = label
            textSize = 9f
            setTextColor(Color.parseColor(COLOR_ACCENT))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            letterSpacing = 0.1f
        }
        container.addView(labelView)
        
        // Value display with premium styling
        val valueView = TextView(context).apply {
            text = defaultValue
            textSize = 11f
            setTextColor(Color.parseColor(COLOR_TEXT))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            tag = "${label}_value"
        }
        container.addView(valueView)
        
        // Vertical seekbar with premium accent
        val sliderContainer = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            layoutParams = LayoutParams(48, 140)
        }
        
        val seekBar = SeekBar(context).apply {
            this.max = max - min
            progress = initial - min
            rotation = -90f
            
            // Premium accent color
            progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(COLOR_SLIDER))
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#333333"))
            
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = progress + min
                    valueView.text = when (label) {
                        "ISO" -> value.toString()
                        "SS" -> "1/$value"
                        "EV" -> {
                            val ev = value / 10f
                            if (ev >= 0) "+${String.format("%.1f", ev)}" else String.format("%.1f", ev)
                        }
                        "WB" -> "${value}K"
                        else -> value.toString()
                    }
                    if (fromUser) onChange(value)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        sliderContainer.addView(seekBar, LayoutParams(140, 40))
        container.addView(sliderContainer)
        
        controlsContainer.addView(container)
    }
    
    private fun addFocusControl() {
        val container = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(8, 16, 8, 16)
            gravity = Gravity.CENTER
        }
        
        val labelView = TextView(context).apply {
            text = "FOCUS"
            textSize = 9f
            setTextColor(Color.parseColor(COLOR_ACCENT))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            letterSpacing = 0.1f
        }
        container.addView(labelView)
        
        // AF Button with premium styling
        val afBtn = createFocusButton("AF", isFocusAuto) {
            isFocusAuto = true
            listener?.onFocusChanged(0f, true)
            updateFocusButtons(it, container.getChildAt(3) as TextView)
        }
        container.addView(afBtn)
        
        // MF Button
        val mfBtn = createFocusButton("MF", !isFocusAuto) {
            isFocusAuto = false
            updateFocusButtons(container.getChildAt(2) as TextView, it)
        }
        container.addView(mfBtn)
        
        controlsContainer.addView(container)
    }
    
    private fun createFocusButton(text: String, isActive: Boolean, onClick: (TextView) -> Unit): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = 11f
            setTextColor(if (isActive) Color.WHITE else Color.parseColor(COLOR_TEXT_DIM))
            setTypeface(null, if (isActive) Typeface.BOLD else Typeface.NORMAL)
            gravity = Gravity.CENTER
            setPadding(16, 8, 16, 8)
            
            background = if (isActive) {
                GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 12f
                    setColor(Color.parseColor(COLOR_ACCENT))
                }
            } else {
                GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 12f
                    setColor(Color.TRANSPARENT)
                    setStroke(1, Color.parseColor("#444444"))
                }
            }
            
            setOnClickListener { onClick(this) }
        }
    }
    
    private fun updateFocusButtons(activeBtn: TextView, inactiveBtn: TextView) {
        activeBtn.setTextColor(Color.WHITE)
        activeBtn.setTypeface(null, Typeface.BOLD)
        activeBtn.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f
            setColor(Color.parseColor(COLOR_ACCENT))
        }
        
        inactiveBtn.setTextColor(Color.parseColor(COLOR_TEXT_DIM))
        inactiveBtn.setTypeface(null, Typeface.NORMAL)
        inactiveBtn.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f
            setColor(Color.TRANSPARENT)
            setStroke(1, Color.parseColor("#444444"))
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
        
        toggleButton.text = if (isExpanded) "◂" else "▸"
    }
    
    fun setIsoAuto() {
        isIsoAuto = true
        listener?.onIsoChanged(currentIso, true)
    }
}
