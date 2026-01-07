package com.raw.camera.ui.controls

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.slider.Slider
import com.raw.camera.R
import kotlin.math.pow

class CameraControlsBottomSheet : BottomSheetDialogFragment() {

    private lateinit var viewModel: CameraControlsViewModel
    
    // Binding manually to avoid setting up ViewBinding for this snippet
    // In real app, use ViewBinding
    private lateinit var isoSlider: Slider
    private lateinit var isoDisplay: TextView
    private lateinit var shutterSlider: Slider
    private lateinit var shutterDisplay: TextView
    private lateinit var focusSlider: Slider
    private lateinit var focusDisplay: TextView
    private lateinit var wbSlider: Slider
    private lateinit var wbDisplay: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_camera_controls, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(CameraControlsViewModel::class.java)

        isoSlider = view.findViewById(R.id.iso_slider)
        isoDisplay = view.findViewById(R.id.iso_display)
        shutterSlider = view.findViewById(R.id.shutter_slider)
        shutterDisplay = view.findViewById(R.id.shutter_display)
        focusSlider = view.findViewById(R.id.focus_slider)
        focusDisplay = view.findViewById(R.id.focus_display)
        wbSlider = view.findViewById(R.id.wb_slider)
        wbDisplay = view.findViewById(R.id.wb_display)

        setupListeners()
    }

    private fun setupListeners() {
        // ISO
        isoSlider.addOnChangeListener { _, value, _ ->
            isoDisplay.text = value.toInt().toString()
            viewModel.setISO(value.toInt())
        }

        // Shutter
        shutterSlider.addOnChangeListener { _, value, _ ->
            val denom = (2.0).pow(value.toDouble()).toInt()
            val text = if (denom >= 1) "1/$denom" else "${(1.0/denom).toInt()}" 
            // Simplified logic: value -5 -> 1/32, value 0 -> 1/1, value 5 -> 32s 
            // Just placeholder visualization
            shutterDisplay.text = text // Actual logic would be more complex
            viewModel.setShutterSpeed(value)
        }

        // Focus
        focusSlider.addOnChangeListener { _, value, _ ->
            val text = if (value >= 9.9f) "∞" else String.format("%.1f m", 1.0f / (value + 0.1f))
            focusDisplay.text = text
            viewModel.setFocusDistance(value)
        }
        
        // WB
        wbSlider.addOnChangeListener { _, value, _ ->
            wbDisplay.text = "${value.toInt()}K"
            viewModel.setWhiteBalance(value.toInt())
        }
    }

    companion object {
        const val TAG = "CameraControlsBottomSheet"
        fun newInstance() = CameraControlsBottomSheet()
    }
}
