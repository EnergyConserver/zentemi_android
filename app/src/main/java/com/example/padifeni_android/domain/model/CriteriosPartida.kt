package com.example.padifeni_android.domain.model

data class CriteriosPartida(
    val dificultad: String = "",
    val categoriasSeleccionadas: List<String> = emptyList()
)

data class OpcionesCreacionPartida(
    val dificultades: List<String> = emptyList(),
    val categorias: List<String> = emptyList()
)
