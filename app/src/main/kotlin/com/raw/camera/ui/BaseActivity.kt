package com.raw.camera.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.raw.camera.R

/**
 * Base activity that applies the correct theme before content creation.
 * Crucial for the Red/Night mode which requires a full theme swap.
 */
abstract class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply Red theme override if needed
        if (ThemeManager.isRedMode(this)) {
            setTheme(R.style.Theme_RawCamPro_Red)
        }
        
        super.onCreate(savedInstanceState)
    }
}
