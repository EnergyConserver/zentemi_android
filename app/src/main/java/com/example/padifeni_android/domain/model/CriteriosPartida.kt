package com.example.padifeni_android.domain.model

/**
 * Parámetros seleccionados por el anfitrión para crear una nueva partida multijugador.
 *
 * @property dificultad Etiqueta de dificultad seleccionada (por ejemplo `"Fácil"`, `"Medio"`).
 * @property categoriasSeleccionadas Lista de secciones temáticas elegidas (o `"Todas"`).
 */
data class CriteriosPartida(
    val dificultad: String = "",
    val categoriasSeleccionadas: List<String> = emptyList()
)

/**
 * Opciones disponibles para configurar una partida desde la pantalla Juega.
 *
 * @property dificultades Etiquetas de dificultad soportadas.
 * @property categorias Etiquetas de secciones disponibles incluyendo `"Todas"`.
 */
data class OpcionesCreacionPartida(
    val dificultades: List<String> = emptyList(),
    val categorias: List<String> = emptyList()
)
