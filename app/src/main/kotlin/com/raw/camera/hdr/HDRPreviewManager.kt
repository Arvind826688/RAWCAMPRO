package com.raw.camera.hdr

import android.graphics.SurfaceTexture
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class HDRPreviewManager(
    private val textureView: TextureView
) : TextureView.SurfaceTextureListener {

    private var surfaceTexture: SurfaceTexture? = null
    private var previewSurface: Surface? = null
    
    // Callback to notify when surface is ready/destroyed, usually to the Activity/Controller
    var onSurfaceAvailable: ((Surface) -> Unit)? = null
    var onSurfaceDestroyed: (() -> Unit)? = null

    init {
        textureView.surfaceTextureListener = this
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        this.surfaceTexture = surface
        // Important: For HDR (10-bit), the buffer format is determined by the Camera OutputConfiguration.
        // TextureView adapts effectively.
        // On some devices, calling surface.setDefaultBufferSize(width, height) is required.
        surface.setDefaultBufferSize(width, height)
        
        val newSurface = Surface(surface)
        previewSurface = newSurface
        onSurfaceAvailable?.invoke(newSurface)
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        // Handle resize if necessary, usually TextureView handles scaling
        surface.setDefaultBufferSize(width, height)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        onSurfaceDestroyed?.invoke()
        previewSurface?.release()
        previewSurface = null
        surfaceTexture = null
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
        // Frame available
    }

    fun getPreviewSurface(): Surface? = previewSurface

    fun release() {
        previewSurface?.release()
        previewSurface = null
    }
}
