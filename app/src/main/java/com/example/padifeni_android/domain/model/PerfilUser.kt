package com.example.padifeni_android.domain.model

/**
 * Modelo de dominio con la información del perfil del usuario autenticado.
 *
 * @property nombre Nombre visible del usuario o correo de respaldo.
 * @property miembroDesde Fecha de registro formateada (`YYYY-MM-DD`).
 * @property puntajeTotal Puntuación histórica acumulada.
 * @property monedas Saldo disponible para gastar en la tienda.
 * @property articuloEquipado Nombre del diseño de carta actualmente equipado.
 */
data class PerfilUser(
    val nombre: String,
    val miembroDesde: String,
    val puntajeTotal: String,
    val monedas: String,
    val articuloEquipado: String = "Ninguno"
)