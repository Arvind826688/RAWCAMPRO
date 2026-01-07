package com.raw.camera.ui

import android.app.Presentation
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView

/**
 * Handles "Clean HDMI" Output by showing a dedicated Presentation on external displays.
 */
class ExternalDisplayService(private val context: Context) {
    
    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private var cleanPresentation: CleanPresentation? = null
    
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {
            updatePresentation()
        }
        override fun onDisplayRemoved(displayId: Int) {
            updatePresentation()
        }
        override fun onDisplayChanged(displayId: Int) {}
    }
    
    init {
        displayManager.registerDisplayListener(displayListener, null)
        updatePresentation()
    }
    
    fun onPause() {
        cleanPresentation?.dismiss()
        cleanPresentation = null
        displayManager.unregisterDisplayListener(displayListener)
    }
    
    private fun updatePresentation() {
        // Find first external display
        val displays = displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
        if (displays.isNotEmpty()) {
            val externalDisplay = displays[0]
            if (cleanPresentation == null || cleanPresentation?.display != externalDisplay) {
                cleanPresentation?.dismiss()
                cleanPresentation = CleanPresentation(context, externalDisplay)
                cleanPresentation?.show()
            }
        } else {
            cleanPresentation?.dismiss()
            cleanPresentation = null
        }
    }
    
    // Simple Presentation that just holds a SurfaceView for video rendering
    class CleanPresentation(context: Context, display: Display) : Presentation(context, display) {
        
        lateinit var surfaceView: SurfaceView
        
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            surfaceView = SurfaceView(context)
            setContentView(surfaceView)
        }
        
        fun getSurfaceHolder(): SurfaceHolder = surfaceView.holder
    }
    
    fun getExternalSurfaceHolder(): SurfaceHolder? {
        // Wait specifically until created? 
        // For simplicity, return if ready.
        return cleanPresentation?.getSurfaceHolder()
    }
}
