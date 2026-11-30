package com.example.padifeni_android.data.local

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Reproductor de audio local basado en [MediaPlayer] para las pistas `.m4a` empaquetadas en `res/raw`.
 * Expone [playingKey] para sincronizar indicadores visuales en la interfaz.
 *
 * @property context Contexto necesario para instanciar [MediaPlayer].
 * @property mediaRepository Repositorio que resuelve UUIDs a recursos raw.
 */
class LocalAudioPlayer(
    private val context: Context,
    private val mediaRepository: LocalMediaRepository
) {
    private var mediaPlayer: MediaPlayer? = null
    private val _playingKey = MutableStateFlow<String?>(null)
    /** Clave lógica del audio actualmente en reproducción (`null` cuando está detenido). */
    val playingKey: StateFlow<String?> = _playingKey.asStateFlow()

    /** Alterna entre reproducir y detener la pista asociada a [uuid] bajo la clave [key]. */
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

    /** Alterna entre reproducir y detener un recurso raw explícito ([resId]) bajo la clave [key]. */
    fun toggleByResId(key: String, @RawRes resId: Int?) {
        if (_playingKey.value == key) {
            stop()
            return
        }
        if (resId != null) {
            playResource(key, resId)
        }
    }

    /** Inicia directamente la reproducción del audio correspondiente a [uuid]. */
    fun playUuid(key: String, uuid: String) {
        val resId = mediaRepository.audioId(uuid) ?: return
        playResource(key, resId)
    }

    /** Inicia directamente la reproducción del recurso raw [resId]. */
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

    /** Detiene la reproducción actual y limpia [playingKey]. */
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

    /** Libera los recursos de [MediaPlayer] al destruirse la pantalla o el ViewModel. */
    fun release() {
        stop()
    }
}