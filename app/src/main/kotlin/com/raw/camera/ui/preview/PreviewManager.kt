package com.raw.camera.ui.preview

import android.graphics.SurfaceTexture
import android.util.Log
import android.view.TextureView

class PreviewManager(
    private val textureView: TextureView,
    private val onSurfaceAvailable: (SurfaceTexture) -> Unit
) : TextureView.SurfaceTextureListener {

    init {
        textureView.surfaceTextureListener = this
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        Log.d(TAG, "Surface available: ${width}x${height}")
        onSurfaceAvailable(surface)
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        // Handle resize if necessary (usually fixed for camera preview)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        Log.d(TAG, "Surface destroyed")
        return true // Release logic handled by Activity/CameraManager
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
        // FPS calculation hook could go here for UI rendering FPS
    }
    
    companion object {
        private const val TAG = "PreviewManager"
    }
}
