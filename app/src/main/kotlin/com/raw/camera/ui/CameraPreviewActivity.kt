package com.raw.camera.ui

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.raw.camera.R
import com.raw.camera.capture.CaptureSessionManager
import com.raw.camera.capture.ImageReaderHandler
import com.raw.camera.capture.RawCameraManager
import com.raw.camera.databinding.ActivityCameraPreviewBinding
import com.raw.camera.encoding.EncodingConfig
import com.raw.camera.encoding.MediaCodecManager
import com.raw.camera.features.TorchController
import com.raw.camera.hardware.DeviceCapabilityManager
import com.raw.camera.hardware.ThermalManager
import com.raw.camera.processing.ThreadedISPPipeline
import com.raw.camera.processing.ISPConfig
import com.raw.camera.ui.settings.SettingsOverlayView
import com.raw.camera.utils.SafeContext
import com.raw.camera.storage.StorageMonitor
import com.raw.camera.audio.AudioEngine
import com.raw.camera.audio.BluetoothAudioManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import kotlin.coroutines.resume

class CameraPreviewActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "CameraPreviewActivity"
    }

    private lateinit var binding: ActivityCameraPreviewBinding

    // Backend Managers
    private lateinit var rawCameraManager: RawCameraManager
    private lateinit var deviceCapabilityManager: DeviceCapabilityManager
    private lateinit var thermalManager: ThermalManager
    private lateinit var safeContext: SafeContext
    private lateinit var torchController: TorchController
    private lateinit var permissionManager: PermissionManager
    
    // Feature Controllers
    private lateinit var timelapseController: com.raw.camera.features.TimelapseController
    private lateinit var remoteServer: com.raw.camera.remote.RemoteControlServer
    private lateinit var audioTrigger: com.raw.camera.features.AudioTriggerDetector
    
    // Capture & Processing
    private var sessionManager: CaptureSessionManager? = null
    private var imageReaderHandler: ImageReaderHandler? = null
    private var mediaCodecManager: MediaCodecManager? = null
    private var ispPipeline: ThreadedISPPipeline? = null
    private var outputBuffer: ByteBuffer? = null
    
    // Storage & Audio
    private lateinit var storageMonitor: StorageMonitor
    private var audioEngine: AudioEngine? = null
    private lateinit var bluetoothAudio: BluetoothAudioManager
    
    // Settings & Profiles
    private lateinit var settingsProfileManager: com.raw.camera.settings.SettingsProfileManager
    // GalleryHelper is an object, no property needed
    private lateinit var storageAccessManager: com.raw.camera.storage.StorageAccessManager
    private lateinit var themeManager: com.raw.camera.ui.theme.ThemeManager
    private lateinit var uiLayoutManager: UiLayoutManager
    
    // UI Helpers
    private lateinit var mainUiController: MainUiController
    
    // Threading
    private var cameraThread: HandlerThread? = null
    private var cameraHandler: Handler? = null
    
    // Camera state
    private var currentCameraDevice: CameraDevice? = null
    private var currentCameraId: String = "0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCameraPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeCoreManagers()
        initializeFeatureControllers()
        initializeStorageAndAudio()
        initializeUIComponents()
        setupListeners()
    }
    
    private fun initializeCoreManagers() {
        rawCameraManager = RawCameraManager(this)
        deviceCapabilityManager = DeviceCapabilityManager(this)
        thermalManager = ThermalManager(this)
        safeContext = SafeContext(this)
        safeContext.installCrashHandler()
        torchController = TorchController(this)
        permissionManager = PermissionManager(this)
    }
    
    private fun initializeFeatureControllers() {
        // TimelapseController requires onCaptureFrame callback
        timelapseController = com.raw.camera.features.TimelapseController {
            // Trigger photo capture on each timelapse interval
            if (::mainUiController.isInitialized) {
                mainUiController.triggerPhoto()
            }
        }
        
        // RemoteControlServer requires port, onRecordStart, onRecordStop callbacks
        remoteServer = com.raw.camera.remote.RemoteControlServer(
            port = 8080,
            onRecordStart = {
                runOnUiThread {
                    if (::mainUiController.isInitialized && !mainUiController.isRecording) {
                        mainUiController.toggleRecording()
                    }
                }
            },
            onRecordStop = {
                runOnUiThread {
                    if (::mainUiController.isInitialized && mainUiController.isRecording) {
                        mainUiController.toggleRecording()
                    }
                }
            }
        )
        
        // AudioTriggerDetector requires just onTrigger callback
        audioTrigger = com.raw.camera.features.AudioTriggerDetector {
            runOnUiThread {
                if (::mainUiController.isInitialized) {
                    mainUiController.triggerPhoto()
                }
            }
        }
    }
    
    private fun initializeStorageAndAudio() {
        storageMonitor = StorageMonitor(
            storageRoot = getExternalFilesDir(null) ?: filesDir,
            listener = object : StorageMonitor.Listener {
                override fun onStorageCritical() {
                    runOnUiThread { 
                        Toast.makeText(this@CameraPreviewActivity, "Storage Critical! Stopping Record.", Toast.LENGTH_LONG).show()
                        if (mainUiController.isRecording) mainUiController.toggleRecording()
                    }
                }
                override fun onStorageLow(remainingBytes: Long) {
                    runOnUiThread { 
                        Toast.makeText(this@CameraPreviewActivity, "Low Storage: ${remainingBytes/1024/1024}MB", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onStorageUpdate(remainingBytes: Long, remainingSeconds: Long) {
                    // Update debug overlay if visible
                }
            }
        )
        
        bluetoothAudio = BluetoothAudioManager(this)
        audioEngine = AudioEngine()
        
        settingsProfileManager = com.raw.camera.settings.SettingsProfileManager(File(filesDir, "profiles"))
        // GalleryHelper is an object (singleton), used directly via GalleryHelper.openLatestMedia(context)
        storageAccessManager = com.raw.camera.storage.StorageAccessManager(contentResolver)
        themeManager = com.raw.camera.ui.theme.ThemeManager(this)
        themeManager.initTheme()
        uiLayoutManager = UiLayoutManager()
    }
    
    private fun initializeUIComponents() {
        // MainUiController will be initialized after camera session is ready
    }
    
    private fun setupListeners() {
        // Onboarding Listener
        binding.onboardingOverlay.listener = object : OnboardingOverlayView.Listener {
            override fun onGrantClicked() {
                permissionManager.requestPermissions()
            }
            override fun onSettingsClicked() {
                permissionManager.launchSettings()
            }
        }
        
        // Thermal Listener
        thermalManager.listener = object : ThermalManager.Listener {
            override fun onThermalWarning() {
                runOnUiThread { 
                    Toast.makeText(this@CameraPreviewActivity, "Phone is hot! Performance reduced.", Toast.LENGTH_SHORT).show() 
                }
            }
            override fun onThermalCritical() {
                runOnUiThread { 
                    Toast.makeText(this@CameraPreviewActivity, "Overheating! Shutting down camera.", Toast.LENGTH_LONG).show() 
                    closeCamera()
                    finish()
                }
            }
        }
        
        // TextureView Listener
        binding.cameraPreview.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: android.graphics.SurfaceTexture, width: Int, height: Int) {
                openCamera()
            }
            override fun onSurfaceTextureSizeChanged(surface: android.graphics.SurfaceTexture, width: Int, height: Int) {}
            override fun onSurfaceTextureDestroyed(surface: android.graphics.SurfaceTexture): Boolean = true
            override fun onSurfaceTextureUpdated(surface: android.graphics.SurfaceTexture) {}
        }
    }

    override fun onResume() {
        super.onResume()
        
        if (!permissionManager.hasAllPermissions()) {
            binding.onboardingOverlay.visibility = View.VISIBLE
        } else {
            binding.onboardingOverlay.visibility = View.GONE
            startBackgroundThread()
            thermalManager.startMonitoring()
            
            if (binding.cameraPreview.isAvailable) {
                openCamera()
            }
        }
    }

    override fun onPause() {
        thermalManager.stopMonitoring()
        audioTrigger.stop()
        remoteServer.stop()
        closeCamera()
        stopBackgroundThread()
        super.onPause()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        bluetoothAudio.stopBluetoothSco()
    }

    private fun openCamera() {
        lifecycleScope.launch {
            try {
                // 1. Find Camera
                currentCameraId = rawCameraManager.findRawCapableCamera() ?: "0"
                if (!deviceCapabilityManager.supportsRaw(currentCameraId)) {
                    runOnUiThread { 
                        Toast.makeText(this@CameraPreviewActivity, "WARNING: This device does not support RAW capture!", Toast.LENGTH_LONG).show() 
                    }
                }
                
                // 2. Open Camera
                val manager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
                val characteristics = manager.getCameraCharacteristics(currentCameraId)
                val camera = openCameraSuspending(manager, currentCameraId)
                
                if (camera == null) {
                    Toast.makeText(this@CameraPreviewActivity, "Failed to open camera", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                currentCameraDevice = camera
                
                // 3. Initialize Output Surfaces
                imageReaderHandler = ImageReaderHandler(1920, 1080)
                cameraHandler?.let { 
                    imageReaderHandler?.setOnImageAvailableListener(it) 
                }
                
                // 4. Initialize Processing Pipeline
                val ispConfig = ISPConfig(enableDemosaicing = true)
                ispPipeline = ThreadedISPPipeline(1920, 1080, ispConfig)
                outputBuffer = ByteBuffer.allocateDirect(1920 * 1080 * 3)
                
                imageReaderHandler?.setFrameListener { rawFrame ->
                    outputBuffer?.let { buf ->
                        ispPipeline?.processFrameAsync(rawFrame, buf) { result ->
                            if (result.success) {
                                Log.d(TAG, "Processed Frame: ${result.processingTimeMs}ms")
                            }
                        }
                    }
                }
                
                // 5. Initialize Video Encoder
                val profile = safeContext.getSafeProfile(currentCameraId) 
                    ?: android.media.CamcorderProfile.get(android.media.CamcorderProfile.QUALITY_1080P)
                
                val videoConfig = EncodingConfig(
                    bitrate = profile.videoBitRate,
                    frameRate = profile.videoFrameRate,
                    mimeType = android.media.MediaFormat.MIMETYPE_VIDEO_HEVC,
                    outputPath = File(getExternalFilesDir(null), "video_${System.currentTimeMillis()}.mp4").absolutePath
                )
                
                mediaCodecManager = MediaCodecManager(profile.videoFrameWidth, profile.videoFrameHeight, videoConfig)
                val videoSurface = mediaCodecManager?.init()
                
                // 6. Initialize Session Manager
                sessionManager = CaptureSessionManager(camera, characteristics)
                sessionManager?.setBackgroundHandler(cameraHandler)
                
                // 7. Create dedicated JPEG ImageReader for still photos
                val jpegImageReader = android.media.ImageReader.newInstance(
                    1920, 1080, 
                    android.graphics.ImageFormat.JPEG, 
                    2
                )
                jpegImageReader.setOnImageAvailableListener({ reader ->
                    val image = reader.acquireLatestImage()
                    if (image != null) {
                        try {
                            val buffer = image.planes[0].buffer
                            val bytes = ByteArray(buffer.remaining())
                            buffer.get(bytes)
                            
                            Log.d(TAG, "Image received! ${bytes.size} bytes")
                            
                            // Use MediaStore API - works on Android 10+
                            val filename = "IMG_${System.currentTimeMillis()}.jpg"
                            val contentValues = android.content.ContentValues().apply {
                                put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, filename)
                                put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                                put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/RAWCAMPRO")
                            }
                            
                            val resolver = contentResolver
                            val uri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                            
                            if (uri != null) {
                                resolver.openOutputStream(uri)?.use { outputStream ->
                                    outputStream.write(bytes)
                                }
                                Log.d(TAG, "Photo saved via MediaStore: $uri")
                                runOnUiThread {
                                    Toast.makeText(this@CameraPreviewActivity, "📷 Saved to Gallery!", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Log.e(TAG, "MediaStore insert returned null URI")
                                // Fallback to app directory
                                val file = File(getExternalFilesDir(null), filename)
                                file.writeBytes(bytes)
                                Log.d(TAG, "Saved to app folder: ${file.absolutePath}")
                                runOnUiThread {
                                    Toast.makeText(this@CameraPreviewActivity, "📷 Saved!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to save photo", e)
                            runOnUiThread {
                                Toast.makeText(this@CameraPreviewActivity, "Save failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        } finally {
                            image.close()
                        }
                    }
                }, cameraHandler)
                
                // 8. Create Session - SIMPLIFIED: only preview + JPEG (no video to prevent failures)
                val previewSurface = Surface(binding.cameraPreview.surfaceTexture)
                val jpegSurface = jpegImageReader.surface
                
                // Only use preview and JPEG - video can be added later when working
                val surfaceList = listOf(previewSurface, jpegSurface)
                
                // Store preview surface reference
                sessionManager?.activePreviewSurface = previewSurface
                
                Log.d(TAG, "Creating session with ${surfaceList.size} surfaces")
                
                val session = sessionManager?.createCaptureSession(
                    surfaces = surfaceList,
                    jpegSurface = jpegSurface,
                    videoSurface = null,  // Skip video for now
                    handler = cameraHandler
                )
                
                if (session != null) {
                    // Start auto-exposure preview
                    sessionManager!!.startAutoExposurePreview(previewSurface)
                    
                    // Initialize UI Controller after session is ready
                    initializeMainUiController()
                    
                    Log.d(TAG, "Camera session started successfully")
                }
                
            } catch (e: CameraAccessException) {
                Log.e(TAG, "Camera access error", e)
                Toast.makeText(this@CameraPreviewActivity, "Camera error: ${e.message}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e(TAG, "Camera open error", e)
                Toast.makeText(this@CameraPreviewActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun initializeMainUiController() {
        sessionManager?.let { manager ->
            mainUiController = MainUiController(
                hudView = binding.mainHud,
                captureManager = manager,
                torchController = torchController,
                settingsOverlay = binding.settingsOverlay,
                onShowControls = { 
                    // Show the Pro Controls bottom sheet
                    com.raw.camera.ui.controls.CameraControlsBottomSheet.newInstance()
                        .show(supportFragmentManager, com.raw.camera.ui.controls.CameraControlsBottomSheet.TAG)
                },
                onFeatureToggle = { feature, enabled ->
                    handleFeatureToggle(feature, enabled)
                },
                onOpenGallery = {
                    // Open gallery using GalleryHelper
                    GalleryHelper.openLatestMedia(this)
                },
                onSwitchCamera = {
                    // Switch between front and back camera
                    switchCamera()
                }
            )
            
            // Initialize settings with camera capabilities
            binding.settingsOverlay.initializeForCamera(currentCameraId)
        }
    }
    
    private fun switchCamera() {
        // Toggle between "0" (back) and "1" (front)
        currentCameraId = if (currentCameraId == "0") "1" else "0"
        closeCamera()
        if (binding.cameraPreview.isAvailable) {
            openCamera()
        }
    }
    
    private fun handleFeatureToggle(feature: String, enabled: Boolean) {
        when (feature) {
            "horizon" -> {
                binding.horizonView.visibility = if (enabled) View.VISIBLE else View.GONE
                if (enabled) binding.horizonView.start() else binding.horizonView.stop()
            }
            "ghost" -> binding.ghostView.visibility = if (enabled) View.VISIBLE else View.GONE
            "timelapse" -> {
                if (enabled) timelapseController.start(lifecycleScope)
                else timelapseController.stop()
            }
            "remote" -> {
                if (enabled) remoteServer.start()
                else remoteServer.stop()
            }
            "audiotrigger" -> {
                if (enabled) audioTrigger.start(lifecycleScope)
                else audioTrigger.stop()
            }
        }
    }
    
    private suspend fun openCameraSuspending(manager: CameraManager, cameraId: String): CameraDevice? = 
        suspendCancellableCoroutine { cont ->
            try {
                manager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                    override fun onOpened(camera: CameraDevice) {
                        if (cont.isActive) cont.resume(camera)
                    }
                    override fun onDisconnected(camera: CameraDevice) {
                        camera.close()
                        if (cont.isActive) cont.resume(null)
                    }
                    override fun onError(camera: CameraDevice, error: Int) {
                        camera.close()
                        if (cont.isActive) cont.resume(null)
                    }
                }, cameraHandler)
            } catch (e: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }

    private fun closeCamera() {
        sessionManager?.close()
        sessionManager = null
        
        imageReaderHandler?.close()
        imageReaderHandler = null
        
        mediaCodecManager?.stop()
        mediaCodecManager = null
        
        ispPipeline?.shutdown()
        ispPipeline = null
        
        currentCameraDevice?.close()
        currentCameraDevice = null
    }

    private fun startBackgroundThread() {
        cameraThread = HandlerThread("CameraBackground").also { it.start() }
        cameraHandler = Handler(cameraThread!!.looper)
    }

    private fun stopBackgroundThread() {
        cameraThread?.quitSafely()
        try {
            cameraThread?.join()
            cameraThread = null
            cameraHandler = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PermissionManager.REQUEST_CODE_PERMISSIONS) {
            if (permissionManager.hasAllPermissions()) {
                binding.onboardingOverlay.visibility = View.GONE
                startBackgroundThread()
                thermalManager.startMonitoring()
                if (binding.cameraPreview.isAvailable) openCamera()
            } else {
                Toast.makeText(this, "Permissions required for camera app.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
