package com.example.padifeni_android.data.local

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocalAudioPlayer(
    private val context: Context,
    private val mediaRepository: LocalMediaRepository
) {
    private var mediaPlayer: MediaPlayer? = null
    private val _playingKey = MutableStateFlow<String?>(null)
    val playingKey: StateFlow<String?> = _playingKey.asStateFlow()

    fun toggleByUuid(key: String, uuid: String) {
        if (_playingKey.value == key) {
            stop()
            return
        }
        val resId = mediaRepository.audioId(uuid)
        if (resId != null) {
            playResource(key, resId)
        }
    }

    fun toggleByResId(key: String, @RawRes resId: Int?) {
        if (_playingKey.value == key) {
            stop()
            return
        }
        if (resId != null) {
            playResource(key, resId)
        }
    }

    fun playUuid(key: String, uuid: String) {
        val resId = mediaRepository.audioId(uuid) ?: return
        playResource(key, resId)
    }

    fun playResId(key: String, @RawRes resId: Int?) {
        if (resId == null) return
        playResource(key, resId)
    }

    private fun playResource(key: String, @RawRes resId: Int) {
        stopInternal(clearKey = false)
        try {
            val player = MediaPlayer.create(context, resId) ?: return
            player.setOnCompletionListener {
                _playingKey.value = null
                it.release()
                if (mediaPlayer === it) {
                    mediaPlayer = null
                }
            }
            mediaPlayer = player
            _playingKey.value = key
            player.start()
        } catch (_: Exception) {
            _playingKey.value = null
        }
    }

    fun stop() {
        stopInternal(clearKey = true)
    }

    private fun stopInternal(clearKey: Boolean) {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            if (clearKey) {
                _playingKey.value = null
            }
        }
    }

    fun release() {
        stop()
    }
}