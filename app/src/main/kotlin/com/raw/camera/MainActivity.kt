package com.raw.camera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.raw.camera.ui.CameraPreviewActivity

/**
 * Main entry point - immediately launches camera after permission check.
 * No intermediate screen - goes directly to camera.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    }

    private val requestMultiplePermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            launchCameraPreview()
        } else {
            Toast.makeText(this, "Camera and audio permissions are required", Toast.LENGTH_LONG).show()
            // Request again or show explanation
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // DIRECT LAUNCH: Skip intermediate screen, go straight to camera
        if (hasAllPermissions()) {
            launchCameraPreview()
        } else {
            // Request permissions first, then launch camera
            requestMultiplePermissionsLauncher.launch(REQUIRED_PERMISSIONS)
        }
    }

    private fun hasAllPermissions(): Boolean {
        return REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun launchCameraPreview() {
        val intent = Intent(this, CameraPreviewActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish() // Close MainActivity so back button goes to home
    }
}