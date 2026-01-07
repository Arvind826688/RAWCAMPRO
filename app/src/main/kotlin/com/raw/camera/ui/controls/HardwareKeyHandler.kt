package com.raw.camera.ui.controls

import android.view.KeyEvent

/**
 * Maps hardware keys (Volume, Headset, Bluetooth Shutter) to app actions.
 */
class HardwareKeyHandler(
    private val onRecordToggle: () -> Unit
) {
    
    /**
     * @return true if event consumed.
     */
    fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Many Bluetooth shutters send VOLUME_UP or Enter
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_HEADSETHOOK,
            KeyEvent.KEYCODE_CAMERA,
            KeyEvent.KEYCODE_ENTER -> {
                onRecordToggle()
                true
            }
            else -> false
        }
    }
    
    fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
         return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_HEADSETHOOK,
            KeyEvent.KEYCODE_CAMERA,
            KeyEvent.KEYCODE_ENTER -> {
                true
            }
            else -> false
        }
    }
}
