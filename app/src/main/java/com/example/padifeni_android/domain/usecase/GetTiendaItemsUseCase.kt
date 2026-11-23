package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.domain.repository.TiendaRepository

class GetTiendaDataUseCase(private val repository: TiendaRepository) {
    suspend fun getItems(forceRefresh: Boolean = false): List<TiendaItem> =
        repository.getTiendaItems(forceRefresh)

    suspend fun getPuntos(forceRefresh: Boolean = false): String =
        repository.getPuntosDisponibles(forceRefresh)

    suspend fun comprarItem(itemId: String) =
        repository.comprarItem(itemId)

    suspend fun equiparItem(itemId: String) =
        repository.equiparItem(itemId)

    suspend fun clearCache() =
        repository.clearCache()
}