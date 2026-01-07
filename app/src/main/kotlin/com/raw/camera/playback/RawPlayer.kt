package com.raw.camera.playback

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class RawPlayer(private val context: Context) {

    private var player: ExoPlayer? = null

    fun initializePlayer(playerView: PlayerView, uri: Uri) {
        if (player == null) {
            player = ExoPlayer.Builder(context).build()
            playerView.player = player
        }

        val mediaItem = MediaItem.fromUri(uri)
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.playWhenReady = true
    }

    fun releasePlayer() {
        player?.release()
        player = null
    }

    fun pause() {
        player?.pause()
    }
    
    fun play() {
        player?.play()
    }
}
