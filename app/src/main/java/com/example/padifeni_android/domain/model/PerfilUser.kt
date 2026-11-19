package com.example.padifeni_android.domain.model

data class PerfilUser(
    val nombre: String,
    val miembroDesde: String,
    val puntajeTotal: String,
    val monedas: String,
    val articuloEquipado: String = "Ninguno"
)