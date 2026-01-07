package com.raw.camera.ui.settings

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.Size
import android.view.Gravity
import android.view.View
import android.widget.*
import com.raw.camera.hardware.DeviceCapabilityManager
import com.raw.camera.benchmarks.StorageBenchmark
import com.raw.camera.storage.StorageEstimator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Dynamic settings overlay that shows only features the device supports.
 * Maximizes hardware potential by detecting and exposing all available capabilities.
 */
class SettingsOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ScrollView(context, attrs, defStyleAttr) {

    interface Listener {
        fun onCloseClicked()
        fun onFlagChanged(key: String, enabled: Boolean)
        fun onActionClicked(action: String)
        fun onResolutionChanged(resolution: Size)
        fun onFrameRateChanged(fps: Int)
        fun onBitrateChanged(mbps: Int)
        fun onHdrModeChanged(mode: String?)
    }

    var listener: Listener? = null
    
    private val container: LinearLayout
    private val capabilityManager by lazy { DeviceCapabilityManager(context) }
    private val storageBenchmark by lazy { StorageBenchmark(context) }
    private val storageEstimator by lazy { StorageEstimator() }
    
    // UI elements for dynamic updates
    private var storageSpeedText: TextView? = null
    private var qualityStatusText: TextView? = null
    private var recordingTimeText: TextView? = null
    private var benchmarkButton: Button? = null
    
    // Current settings
    private var currentCameraId: String = "0"
    private var currentStorageSpeedMBps: Double = 50.0
    private var capabilities: DeviceCapabilityManager.CameraCapabilities? = null

    init {
        setBackgroundColor(Color.parseColor("#E6121212")) // Dark semi-transparent
        isFillViewport = true
        
        container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        addView(container)
        
        buildStaticHeader()
    }
    
    private fun buildStaticHeader() {
        // Title
        container.addView(TextView(context).apply {
            text = "⚙ Camera Settings"
            textSize = 22f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        })
    }
    
    /**
     * Call this when camera is ready to populate settings based on detected capabilities.
     */
    fun initializeForCamera(cameraId: String) {
        currentCameraId = cameraId
        capabilities = capabilityManager.getFullCapabilities(cameraId)
        
        // Clear existing dynamic content
        container.removeAllViews()
        buildStaticHeader()
        
        capabilities?.let { caps ->
            buildCameraInfoSection(caps)
            buildResolutionSection(caps)
            buildFrameRateSection(caps)
            buildHdrSection(caps)
            buildQualitySection(caps)
            buildManualControlsSection(caps)
            buildFeatureTogglesSection(caps)
            buildStorageInfoSection()
        }
        
        buildCloseButton()
    }
    
    private fun buildCameraInfoSection(caps: DeviceCapabilityManager.CameraCapabilities) {
        addSectionHeader("📷 Camera Capabilities")
        
        val infoLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 16, 24, 16)
        }
        
        // Show detected capabilities
        val features = mutableListOf<String>()
        if (caps.supportsRaw) features.add("✓ RAW Capture")
        if (caps.supports10Bit) features.add("✓ 10-bit HDR")
        if (caps.supportsManualSensor) features.add("✓ Manual Controls")
        if (caps.supportsOis) features.add("✓ Optical Stabilization")
        if (caps.supportsEis) features.add("✓ Electronic Stabilization")
        if (caps.supportsBurstCapture) features.add("✓ Burst Capture")
        if (caps.hasFlash) features.add("✓ Flash")
        if (caps.supportsHighSpeed) features.add("✓ Slow Motion")
        if (caps.maxFaceCount > 0) features.add("✓ Face Detection (${caps.maxFaceCount})")
        
        features.forEach { feature ->
            infoLayout.addView(TextView(context).apply {
                text = feature
                textSize = 14f
                setTextColor(Color.parseColor("#4CAF50"))
                setPadding(0, 4, 0, 4)
            })
        }
        
        // Sensor info
        caps.sensorSize?.let { size ->
            infoLayout.addView(TextView(context).apply {
                text = "Sensor: ${String.format("%.1f", size.width)}mm × ${String.format("%.1f", size.height)}mm"
                textSize = 12f
                setTextColor(Color.GRAY)
                setPadding(0, 8, 0, 0)
            })
        }
        
        caps.isoRange?.let { range ->
            infoLayout.addView(TextView(context).apply {
                text = "ISO: ${range.lower} - ${range.upper}"
                textSize = 12f
                setTextColor(Color.GRAY)
            })
        }
        
        container.addView(infoLayout, marginParams(bottom = 16))
    }
    
    private fun buildResolutionSection(caps: DeviceCapabilityManager.CameraCapabilities) {
        if (caps.videoResolutions.isEmpty()) return
        
        addSectionHeader("📐 Resolution")
        
        val spinner = Spinner(context).apply {
            setBackgroundColor(Color.parseColor("#2D2D2D"))
        }
        
        val resolutionLabels = caps.videoResolutions.map { "${it.width}×${it.height}" }
        spinner.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, resolutionLabels)
        
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                (view as? TextView)?.setTextColor(Color.WHITE)
                listener?.onResolutionChanged(caps.videoResolutions[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        
        container.addView(spinner, marginParams(bottom = 16))
    }
    
    private fun buildFrameRateSection(caps: DeviceCapabilityManager.CameraCapabilities) {
        if (caps.supportedFrameRates.isEmpty()) return
        
        addSectionHeader("🎬 Frame Rate")
        
        val radioGroup = RadioGroup(context).apply {
            orientation = RadioGroup.HORIZONTAL
        }
        
        caps.supportedFrameRates.forEach { fps ->
            val rb = RadioButton(context).apply {
                text = "${fps} fps"
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FF5722"))
                setOnClickListener { listener?.onFrameRateChanged(fps) }
            }
            radioGroup.addView(rb)
        }
        
        // Select 30fps as default if available
        (radioGroup.getChildAt(caps.supportedFrameRates.indexOf(30).coerceAtLeast(0)) as? RadioButton)?.isChecked = true
        
        container.addView(radioGroup, marginParams(bottom = 16))
    }
    
    private fun buildHdrSection(caps: DeviceCapabilityManager.CameraCapabilities) {
        if (caps.hdrModes.isEmpty()) return
        
        addSectionHeader("🌈 HDR Mode")
        
        val spinner = Spinner(context).apply {
            setBackgroundColor(Color.parseColor("#2D2D2D"))
        }
        
        val modes = listOf("Off") + caps.hdrModes
        spinner.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, modes)
        
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                (view as? TextView)?.setTextColor(Color.WHITE)
                listener?.onHdrModeChanged(if (position == 0) null else modes[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        
        container.addView(spinner, marginParams(bottom = 16))
    }
    
    private fun buildQualitySection(caps: DeviceCapabilityManager.CameraCapabilities) {
        addSectionHeader("📊 Video Quality")
        
        val qualityLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 16, 24, 16)
        }
        
        // Bitrate slider
        qualityLayout.addView(TextView(context).apply {
            text = "Bitrate: 50 Mbps"
            textSize = 14f
            setTextColor(Color.WHITE)
            tag = "bitrate_label"
        })
        
        val bitrateSeek = SeekBar(context).apply {
            max = 200
            progress = 50
            progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FF5722"))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val label = qualityLayout.findViewWithTag<TextView>("bitrate_label")
                    label?.text = "Bitrate: $progress Mbps"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    listener?.onBitrateChanged(seekBar?.progress ?: 50)
                }
            })
        }
        qualityLayout.addView(bitrateSeek)
        
        // Benchmark button
        benchmarkButton = Button(context).apply {
            text = "🚀 Benchmark Storage"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#FF5722"))
            setOnClickListener { runStorageBenchmark() }
        }
        qualityLayout.addView(benchmarkButton, marginParams(top = 16))
        
        // Storage speed display
        storageSpeedText = TextView(context).apply {
            text = "Storage speed: Not tested"
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(0, 8, 0, 0)
        }
        qualityLayout.addView(storageSpeedText)
        
        // Quality status indicator
        qualityStatusText = TextView(context).apply {
            text = ""
            textSize = 14f
            setPadding(0, 4, 0, 0)
        }
        qualityLayout.addView(qualityStatusText)
        
        container.addView(qualityLayout, marginParams(bottom = 16))
    }
    
    private fun buildManualControlsSection(caps: DeviceCapabilityManager.CameraCapabilities) {
        if (!caps.supportsManualSensor) return
        
        addSectionHeader("🎛️ Manual Controls")
        
        // ISO range info
        caps.isoRange?.let { range ->
            addSwitch("Enable Manual ISO (${range.lower}-${range.upper})", "manual_iso")
        }
        
        // Focus
        if (caps.minFocusDistance > 0) {
            addSwitch("Enable Manual Focus", "manual_focus")
        }
        
        // White balance
        if (caps.awbModes.size > 1) {
            addSwitch("Enable Manual White Balance", "manual_wb")
        }
    }
    
    private fun buildFeatureTogglesSection(caps: DeviceCapabilityManager.CameraCapabilities) {
        addSectionHeader("✨ Features")
        
        addSwitch("Audio DSP (Wind Reduction)", "pref_audio_dsp")
        addSwitch("Privacy Mode (Strip EXIF)", "pref_privacy")
        addSwitch("Show Horizon Level", "horizon")
        
        if (caps.supportsOis || caps.supportsEis) {
            addSwitch("Video Stabilization", "stabilization")
        }
        
        if (caps.maxFaceCount > 0) {
            addSwitch("Face Detection", "face_detect")
        }
        
        if (caps.supportsRaw) {
            addSwitch("Save RAW Photos", "save_raw")
        }
        
        addSwitch("Ghost Overlay", "ghost")
        addSwitch("Grid Lines", "grid")
    }
    
    private fun buildStorageInfoSection() {
        addSectionHeader("💾 Storage")
        
        val storageLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 16, 24, 16)
        }
        
        recordingTimeText = TextView(context).apply {
            text = "Est. recording time: Calculating..."
            textSize = 14f
            setTextColor(Color.WHITE)
        }
        storageLayout.addView(recordingTimeText)
        
        container.addView(storageLayout, marginParams(bottom = 16))
    }
    
    private fun buildCloseButton() {
        val btnClose = Button(context).apply {
            text = "✕ Close"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#333333"))
            setOnClickListener { listener?.onCloseClicked() }
        }
        container.addView(btnClose, marginParams(top = 24))
    }
    
    private fun addSectionHeader(title: String) {
        container.addView(TextView(context).apply {
            text = title
            textSize = 16f
            setTextColor(Color.parseColor("#FF5722"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 16, 0, 8)
        })
    }
    
    private fun addSwitch(label: String, key: String) {
        val cb = CheckBox(context).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 15f
            buttonTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FF5722"))
            setPadding(16, 12, 16, 12)
            setOnCheckedChangeListener { _, isChecked ->
                listener?.onFlagChanged(key, isChecked)
            }
        }
        container.addView(cb)
    }
    
    private fun marginParams(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = top
            bottomMargin = bottom
        }
    }
    
    private fun runStorageBenchmark() {
        benchmarkButton?.isEnabled = false
        benchmarkButton?.text = "Testing..."
        storageSpeedText?.text = "Running benchmark (10 seconds)..."
        
        CoroutineScope(Dispatchers.Main).launch {
            val result = withContext(Dispatchers.IO) {
                storageBenchmark.runBenchmark(100) // 100MB test
            }
            
            benchmarkButton?.isEnabled = true
            benchmarkButton?.text = "🚀 Benchmark Storage"
            
            if (result.success) {
                currentStorageSpeedMBps = result.writeSpeedMBps
                storageSpeedText?.text = "Storage speed: ${String.format("%.1f", result.writeSpeedMBps)} MB/s"
                
                // Update quality status
                val targetBitrateBps = 50_000_000L / 8 // 50 Mbps in bytes
                val measuredBps = (result.writeSpeedMBps * 1024 * 1024).toLong()
                val status = storageEstimator.getQualityStatus(measuredBps, targetBitrateBps)
                
                qualityStatusText?.text = when (status) {
                    StorageEstimator.QualityStatus.GREEN -> "✅ Excellent - Max quality recommended"
                    StorageEstimator.QualityStatus.YELLOW -> "⚠️ Good - Some quality reduction may be needed"
                    StorageEstimator.QualityStatus.RED -> "❌ Slow storage - Reduce bitrate"
                }
                qualityStatusText?.setTextColor(when (status) {
                    StorageEstimator.QualityStatus.GREEN -> Color.parseColor("#4CAF50")
                    StorageEstimator.QualityStatus.YELLOW -> Color.parseColor("#FFC107")
                    StorageEstimator.QualityStatus.RED -> Color.parseColor("#F44336")
                })
                
                // Show recommendation
                listener?.onActionClicked("storage_benchmark_complete")
            } else {
                storageSpeedText?.text = "Benchmark failed"
            }
        }
    }
    
    /**
     * Update estimated recording time based on current settings.
     */
    fun updateRecordingTime(bitrateMbps: Int) {
        val bitrateBytes = (bitrateMbps * 1_000_000L) / 8
        val storageRoot = context.getExternalFilesDir(null) ?: return
        val seconds = storageEstimator.calculateRemainingSeconds(bitrateBytes, storageRoot)
        
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        
        recordingTimeText?.text = when {
            hours > 24 -> "Est. recording time: 24+ hours"
            hours > 0 -> "Est. recording time: ${hours}h ${minutes}m"
            minutes > 0 -> "Est. recording time: ${minutes} minutes"
            else -> "Est. recording time: <1 minute"
        }
    }
}

