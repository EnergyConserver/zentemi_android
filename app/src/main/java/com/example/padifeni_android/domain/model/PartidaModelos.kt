package com.example.padifeni_android.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

/**
 * Modalidad de presentación visual o sonora para preguntas y cartas de respuesta.
 */
enum class ModalidadContenido {
    TEXT,
    IMAGE,
    AUDIO;

    companion object {
        /** Traduce el tipo recibido desde el backend (`"image"`, `"audio"` o texto). */
        fun fromBackend(type: String): ModalidadContenido = when (type.trim().lowercase()) {
            "image" -> IMAGE
            "audio" -> AUDIO
            else -> TEXT
        }
    }
}

/**
 * Representación lista para UI de la pregunta activa en una ronda.
 *
 * @property content Texto visible o UUID del recurso cuando es imagen/audio.
 * @property modalidad Modalidad de presentación ([ModalidadContenido]).
 * @property imageRes Drawable local si [modalidad] es [ModalidadContenido.IMAGE].
 * @property audioRes Recurso raw local si [modalidad] es [ModalidadContenido.AUDIO].
 */
data class PreguntaActual(
    val content: String,
    val modalidad: ModalidadContenido,
    @DrawableRes val imageRes: Int? = null,
    @RawRes val audioRes: Int? = null
)

/**
 * Carta de respuesta mostrada en el abanico inferior durante una ronda.
 * Por contrato, nunca utiliza modalidad de audio.
 *
 * @property id Identificador de respuesta esperado en `submit_answer`.
 * @property content Texto visible o UUID de imagen.
 * @property modalidad Modalidad de presentación ([ModalidadContenido.TEXT] o [ModalidadContenido.IMAGE]).
 * @property imageRes Drawable local cuando la carta muestra una imagen.
 */
data class CartaOpcion(
    val id: String,
    val content: String,
    val modalidad: ModalidadContenido,
    @DrawableRes val imageRes: Int? = null
)

/**
 * Entrada de la tabla de clasificación final al concluir una partida.
 *
 * @property puesto Posición ordenada por puntaje descendente (base 1).
 * @property playerId Identificador del jugador recibido desde el servidor.
 * @property nombre Nombre mostrado en el podio/lista.
 * @property puntos Puntaje final acumulado en la sesión.
 * @property esUsuario Indica si corresponde al jugador local.
 */
data class RankingPlayer(
    val puesto: Int,
    val playerId: String,
    val nombre: String,
    val puntos: Int,
    val esUsuario: Boolean = false
)

/**
 * Etapas del flujo de navegación dentro de una sesión de juego multijugador.
 */
enum class EstadoFlujoJuego {
    CONFIGURACION,
    SALA_ESPERA,
    EN_CURSO,
    TERMINADA
}

/**
 * Estado reactivo completo de la sesión multijugador compartido entre las pantallas de `juega_flow`.
 */
data class PartidaState(
    val flujo: EstadoFlujoJuego = EstadoFlujoJuego.CONFIGURACION,
    val sessionId: String = "",
    val joinCode: String = "",
    val esHost: Boolean = false,
    val estadoConexion: String = "Desconectado",
    val jugadoresConectados: Int = 0,
    val rondaActual: Int = 0,
    val totalRondas: Int = 0,
    val segundosRestantes: Int = 0,
    val tusPuntos: Int = 0,
    val pregunta: PreguntaActual? = null,
    val opcionesCartas: List<CartaOpcion> = emptyList(),
    val cartaSeleccionadaId: String? = null,
    val yaRespondioRonda: Boolean = false,
    val ultimaRespuestaCorrecta: Boolean? = null,
    val puntosGanadosRonda: Int = 0,
    val equippedCardRes: Int? = null,
    val audioReproduciendoseId: String? = null,
    val rankingFinal: List<RankingPlayer> = emptyList(),
    val isLoading: Boolean = false,
    val errorMensaje: String? = null
)