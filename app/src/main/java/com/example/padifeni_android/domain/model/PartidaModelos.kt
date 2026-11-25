package com.example.padifeni_android.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

enum class ModalidadContenido {
    TEXT,
    IMAGE,
    AUDIO;

    companion object {
        fun fromBackend(type: String): ModalidadContenido = when (type.trim().lowercase()) {
            "image" -> IMAGE
            "audio" -> AUDIO
            else -> TEXT
        }
    }
}

data class PreguntaActual(
    val content: String,
    val modalidad: ModalidadContenido,
    @DrawableRes val imageRes: Int? = null,
    @RawRes val audioRes: Int? = null
)

data class CartaOpcion(
    val id: String,
    val content: String,
    val modalidad: ModalidadContenido,
    @DrawableRes val imageRes: Int? = null,
    @RawRes val audioRes: Int? = null
)

data class RankingPlayer(
    val puesto: Int,
    val playerId: String,
    val nombre: String,
    val puntos: Int,
    val esUsuario: Boolean = false
)

enum class EstadoFlujoJuego {
    CONFIGURACION,
    SALA_ESPERA,
    EN_CURSO,
    TERMINADA
}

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