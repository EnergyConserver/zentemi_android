package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.TiendaItem

interface TiendaRepository {
    suspend fun getTiendaItems(): List<TiendaItem>
    suspend fun getPuntosDisponibles(): String
}