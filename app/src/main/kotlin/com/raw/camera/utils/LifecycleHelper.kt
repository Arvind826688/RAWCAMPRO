package com.raw.camera.utils

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Helper to manage app lifecycle events that affect camera stability.
 * Handles Screen Off events to stop recording cleanly.
 */
class LifecycleHelper(
    private val context: Context,
    private val onScreenOff: () -> Unit
) : DefaultLifecycleObserver {

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) {
                Log.d("LifecycleHelper", "Screen turned off. Triggering safety shutdown.")
                onScreenOff()
            }
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        context.registerReceiver(screenReceiver, filter)
    }

    override fun onPause(owner: LifecycleOwner) {
        try {
            context.unregisterReceiver(screenReceiver)
        } catch (e: IllegalArgumentException) {
            // Ignore if not registered
        }
    }
}
