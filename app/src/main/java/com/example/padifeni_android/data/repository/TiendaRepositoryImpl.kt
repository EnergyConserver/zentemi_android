package com.example.padifeni_android.data.repository

import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.domain.repository.TiendaRepository

class TiendaRepositoryImpl : TiendaRepository {
    override suspend fun getTiendaItems(): List<TiendaItem> {
        return listOf(
            TiendaItem(
                id = 1,
                imageRes = R.drawable.ic_logo,
                title = "Rosa 500P",
                price = 500
            ),
            TiendaItem(
                id = 2,
                imageRes = R.drawable.ic_logo,
                title = "Verde 500P",
                price = 500
            ),
            TiendaItem(
                id = 3,
                imageRes = R.drawable.ic_logo,
                title = "Azul fuerte 500P",
                price = 500
            ),
            TiendaItem(
                id = 4,
                imageRes = R.drawable.ic_logo,
                title = "Morado 500P",
                price = 500
            )
        )
    }

    override suspend fun getPuntosDisponibles(): String {
        return "1742"
    }
}