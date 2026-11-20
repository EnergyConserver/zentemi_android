package com.example.padifeni_android.data.local

import android.content.Context
import android.media.MediaPlayer

class LocalAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val repo = LocalMediaRepository(appContext)
    private var player: MediaPlayer? = null

    fun play(uuid: String): Boolean {
        val resId = repo.audioId(uuid) ?: return false
        release()
        val current = MediaPlayer.create(appContext, resId) ?: return false
        player = current
        current.setOnCompletionListener { mp ->
            mp.release()
            if (player === mp) player = null
        }
        current.start()
        return true
    }

    fun release() {
        player?.release()
        player = null
    }
}