package com.raw.camera.ui

import android.view.View
import com.raw.camera.capture.CaptureSessionManager
import com.raw.camera.features.TorchController
import kotlinx.coroutines.launch

/**
 * Controller to glue the MainHudView events to the backend logic.
 * Manages UI state changes (Photo vs Video mode).
 */
class MainUiController(
    private val hudView: MainHudView,
    private val captureManager: CaptureSessionManager,
    private val torchController: TorchController,
    private val settingsOverlay: com.raw.camera.ui.settings.SettingsOverlayView? = null,
    private val onShowControls: () -> Unit,
    private val onFeatureToggle: (String, Boolean) -> Unit,
    private val onOpenGallery: () -> Unit = {},
    private val onSwitchCamera: () -> Unit = {}
) : MainHudView.Listener, ModeSelectorView.Listener, com.raw.camera.ui.settings.SettingsOverlayView.Listener {

    private var currentMode = ModeSelectorView.Mode.PHOTO
    var isRecording = false
        private set
    private var flashEnabled = false

    init {
        hudView.listener = this
        hudView.modeSelector.listener = this
        settingsOverlay?.listener = this
        
        updateUiForMode(currentMode)
        settingsOverlay?.visibility = View.GONE
    }

    override fun onShutterClicked() {
        when (currentMode) {
            ModeSelectorView.Mode.PHOTO -> capturePhoto()
            ModeSelectorView.Mode.PRO_PHOTO -> capturePhoto()
            ModeSelectorView.Mode.BURST -> captureBurst()
            ModeSelectorView.Mode.ASTRO -> captureAstro()
            ModeSelectorView.Mode.LONG_EXP -> captureLongExposure()
            
            // Video modes
            ModeSelectorView.Mode.VIDEO,
            ModeSelectorView.Mode.PRO_VIDEO,
            ModeSelectorView.Mode.CINE,
            ModeSelectorView.Mode.SLOW_MO,
            ModeSelectorView.Mode.TIMELAPSE,
            ModeSelectorView.Mode.OPENGATE -> toggleRecording()
            
            // Interval mode - start/stop intervalometer
            ModeSelectorView.Mode.INTERVAL -> toggleIntervalometer()
        }
    }

    override fun onSettingsClicked() {
        settingsOverlay?.visibility = View.VISIBLE
    }
    
    override fun onControlsClicked() {
        onShowControls()
    }
    
    // --- Settings Listener ---
    override fun onCloseClicked() {
        settingsOverlay?.visibility = View.GONE
    }
    
    override fun onFlagChanged(key: String, enabled: Boolean) {
        if (key == "auto_exposure") {
            captureManager.updateConfig { it.copy(iso = if (enabled) 100 else 800) }
        } else {
            onFeatureToggle(key, enabled)
        }
    }
    
    override fun onActionClicked(action: String) {
        when(action) {
            "action_theme" -> { /* Toggle theme */ }
            "storage_benchmark_complete" -> { /* Could update UI or show notification */ }
        }
    }
    
    override fun onResolutionChanged(resolution: android.util.Size) {
        // Update capture config with new resolution
        captureManager.updateConfig { it.copy(targetResolution = resolution) }
    }
    
    override fun onFrameRateChanged(fps: Int) {
        // Update capture config with new frame rate
        captureManager.updateConfig { it.copy(frameRate = fps) }
    }
    
    override fun onBitrateChanged(mbps: Int) {
        // Store bitrate for video encoding - would be used when starting recording
        onFeatureToggle("bitrate_mbps", true) // Signal to activity with bitrate value
    }
    
    override fun onHdrModeChanged(mode: String?) {
        // Enable/disable HDR based on mode selection
        onFeatureToggle("hdr_mode", mode != null)
    }

    override fun onFlashToggleClicked() {
        flashEnabled = !flashEnabled
        torchController.toggleTorch("0")
        hudView.setFlashState(flashEnabled)
    }

    override fun onSwitchCameraClicked() {
        onSwitchCamera()
    }

    override fun onGalleryClicked() {
        onOpenGallery()
    }

    override fun onModeSelected(mode: ModeSelectorView.Mode) {
        currentMode = mode
        updateUiForMode(mode)
    }

    private fun updateUiForMode(mode: ModeSelectorView.Mode) {
        val isVideo = hudView.modeSelector.isVideoMode()
        hudView.setShutterLook(isVideo, isRecording)
    }

    fun triggerPhoto() {
        capturePhoto()
    }

    private fun capturePhoto() {
        hudView.animateShutter()
        android.util.Log.d("MainUiController", "Capture photo requested")
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) { 
            captureManager.takePhoto { success ->
                android.util.Log.d("MainUiController", "Photo capture result: $success")
                // Image saving is handled by the ImageReader listener in CameraPreviewActivity
            }
        }
    }

    fun toggleRecording() {
        isRecording = !isRecording
        hudView.setShutterLook(true, isRecording)
        if (isRecording) {
            captureManager.startRecording()
        } else {
            captureManager.stopRecording()
        }
    }
    
    private fun captureBurst() {
        hudView.animateShutter()
        // TODO: Implement burst capture using BurstCaptureEngine
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            captureManager.takePhoto { _ -> }
        }
    }
    
    private fun captureAstro() {
        hudView.animateShutter()
        // TODO: Implement astrophotography with long exposure stacking
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            captureManager.takePhoto { _ -> }
        }
    }
    
    private fun captureLongExposure() {
        hudView.animateShutter()
        // TODO: Implement long exposure with configurable duration
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            captureManager.takePhoto { _ -> }
        }
    }
    
    private var intervalometerRunning = false
    
    private fun toggleIntervalometer() {
        intervalometerRunning = !intervalometerRunning
        hudView.setShutterLook(false, intervalometerRunning)
        if (intervalometerRunning) {
            // TODO: Start intervalometer with TimelapseController
            onFeatureToggle("intervalometer_start", true)
        } else {
            onFeatureToggle("intervalometer_stop", true)
        }
    }
}
