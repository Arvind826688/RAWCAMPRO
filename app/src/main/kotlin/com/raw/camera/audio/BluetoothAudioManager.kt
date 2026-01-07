package com.raw.camera.audio

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.util.Log

class BluetoothAudioManager(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var isBluetoothConnected = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (AudioManager.ACTION_SCO_AUDIO_STATE_UPDATED == action) {
                val state = intent.getIntExtra(AudioManager.EXTRA_SCO_AUDIO_STATE, AudioManager.SCO_AUDIO_STATE_DISCONNECTED)
                if (state == AudioManager.SCO_AUDIO_STATE_CONNECTED) {
                   Log.d("BTAudio", "Bluetooth SCO Connected")
                   isBluetoothConnected = true
                } else if (state == AudioManager.SCO_AUDIO_STATE_DISCONNECTED) {
                   Log.d("BTAudio", "Bluetooth SCO Disconnected")
                   isBluetoothConnected = false
                }
            }
        }
    }

    fun startBluetoothSco() {
        if (!audioManager.isBluetoothScoAvailableOffCall) {
            Log.e("BTAudio", "SCO not available off call")
            return
        }
        
        context.registerReceiver(receiver, IntentFilter(AudioManager.ACTION_SCO_AUDIO_STATE_UPDATED))
        
        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION // Often needed to force SCO
        audioManager.startBluetoothSco()
        audioManager.isBluetoothScoOn = true
    }

    fun stopBluetoothSco() {
        try {
            audioManager.stopBluetoothSco()
            audioManager.isBluetoothScoOn = false
            audioManager.mode = AudioManager.MODE_NORMAL
            context.unregisterReceiver(receiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
