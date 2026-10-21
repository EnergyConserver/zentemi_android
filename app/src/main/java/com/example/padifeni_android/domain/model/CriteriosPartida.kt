package com.example.padifeni_android.domain.model

data class CriteriosPartida(
    val partidaPredeterminada: Boolean = true,
    val jugadoresMaximos: Int = 4,
    val categoria: String = "General",
    val dificultad: String = "Media",
    val duracionPorRonda: Int = 30, // en segundos
    val permitirPistas: Boolean = true,
    val esPrivada: Boolean = false,
    val cantidadRondas: Int = 5
)
