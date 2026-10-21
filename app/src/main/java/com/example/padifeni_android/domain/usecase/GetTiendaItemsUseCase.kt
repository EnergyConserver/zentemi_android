package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.domain.repository.TiendaRepository

class GetTiendaDataUseCase(private val repository: TiendaRepository) {
    suspend fun getItems(): List<TiendaItem> {
        return repository.getTiendaItems()
    }

    suspend fun getPuntos(): String {
        return repository.getPuntosDisponibles()
    }
}