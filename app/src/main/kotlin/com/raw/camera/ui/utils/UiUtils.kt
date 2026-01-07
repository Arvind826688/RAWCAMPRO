package com.raw.camera.ui.utils

import android.view.View
import com.google.android.material.snackbar.Snackbar

object UiUtils {
    
    fun showSnackbar(view: View, message: String, length: Int = Snackbar.LENGTH_SHORT) {
        Snackbar.make(view, message, length).show()
    }

    fun showError(view: View, message: String) {
        Snackbar.make(view, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(view.context.getColor(android.R.color.holo_red_dark))
            .setTextColor(view.context.getColor(android.R.color.white))
            .show()
    }
}
