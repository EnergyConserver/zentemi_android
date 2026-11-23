package com.example.padifeni_android.domain.model

// 1. Estado global de la partida que incluye el tiempo, tus puntos, el ranking y las cartas actuales
data class PartidaState(
    val tiempoRestante: String = "20:10",
    val tusPuntos: Int = 100,
    val audioUrl: String? = null,
    val ranking: List<RankingPlayer> = emptyList(),
    val opcionesCartas: List<CartaOpcion> = emptyList()
)

// 2. Modelo para los puestos de la tabla de posiciones
data class RankingPlayer(
    val puesto: Int,
    val nombre: String,
    val puntos: Int,
    val esUsuario: Boolean = false
)

// 3. Modelo para las cartas de opción disponibles en la mesa
data class CartaOpcion(
    val id: Int,
    val texto: String,
    val imageRes: Int? = null,
    val esCorrecta: Boolean = false
)

data class SalaEsperaState(
    val pin: String = "",
    val esHost: Boolean = false,
    val estadoConexion: String = "connected",
    val jugadoresConectados: Int = 1
)

data class ResultadoPartida(
    val puntuacionFinal: Int = 0,
    val posicionFinal: Int = 1,
    val rankingFinal: List<RankingPlayer> = emptyList()
)