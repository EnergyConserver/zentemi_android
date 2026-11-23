package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.TiendaItem

interface TiendaRepository {
    suspend fun getTiendaItems(forceRefresh: Boolean = false): List<TiendaItem>
    suspend fun getPuntosDisponibles(forceRefresh: Boolean = false): String
    suspend fun comprarItem(itemId: String)
    suspend fun equiparItem(itemId: String)
    suspend fun getEquippedItemName(): String
    suspend fun clearCache()
}