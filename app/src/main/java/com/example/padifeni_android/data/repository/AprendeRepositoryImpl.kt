package com.example.padifeni_android.data.repository

import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.repository.AprendeRepository

class AprendeRepositoryImpl : AprendeRepository {
    override suspend fun getAprendeItems(): List<AprendeItem> {
        return listOf(
            AprendeItem(
                id = 1,
                imageRes = R.drawable.ic_logo, // Cámbialo por tu recurso de imagen real (ej: R.drawable.img_luna)
                title = "Zäna",
                subtitle = "Luna"
            ),
            AprendeItem(
                id = 2,
                imageRes = R.drawable.ic_logo, // Cámbialo por tu recurso de imagen real (ej: R.drawable.img_montana)
                title = "t'öhö",
                subtitle = "Montaña / Cerro"
            )
            // ¡Si quieres añadir otra tarjeta, solo copia otro bloque AprendeItem aquí abajo!
        )
    }
}