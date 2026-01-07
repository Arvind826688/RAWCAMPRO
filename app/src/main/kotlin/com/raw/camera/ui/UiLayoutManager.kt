package com.raw.camera.ui

import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout

/**
 * Handles UI customization (Left vs Right handed).
 */
class UiLayoutManager {

    /**
     * Moves a view to the left or right side of the parent (assuming RelativeLayout).
     */
    fun setHandedness(view: View, isLeftHanded: Boolean) {
        val params = view.layoutParams as? RelativeLayout.LayoutParams ?: return
        
        // Clear previous rules
        params.removeRule(RelativeLayout.ALIGN_PARENT_LEFT)
        params.removeRule(RelativeLayout.ALIGN_PARENT_RIGHT)
        params.removeRule(RelativeLayout.ALIGN_PARENT_START)
        params.removeRule(RelativeLayout.ALIGN_PARENT_END)
        
        if (isLeftHanded) {
            params.addRule(RelativeLayout.ALIGN_PARENT_LEFT)
        } else {
            params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT)
        }
        
        view.layoutParams = params
    }
    
    // Helper to flip an entire toolbar?
    fun mirrorToolbar(toolbar: ViewGroup) {
        toolbar.scaleX = -1f // Flips the layout visually
        // Then flip children back so text isn't backwards?
        for (i in 0 until toolbar.childCount) {
            toolbar.getChildAt(i).scaleX = -1f
        }
    }
}
