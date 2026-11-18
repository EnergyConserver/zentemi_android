package com.example.padifeni_android.data.repository

import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.repository.AprendeRepository

class AprendeRepositoryImpl : AprendeRepository {
    override suspend fun getAprendeItems(): List<AprendeItem> {
        return listOf(
            AprendeItem(id = 1, imageRes = R.drawable.ic_logo, title = "Zäna", subtitle = "Luna", category = "Objetos"),
            AprendeItem(id = 2, imageRes = R.drawable.ic_logo, title = "t'öhö", subtitle = "Montaña / Cerro", category = "Objetos"),
            AprendeItem(id = 3, imageRes = R.drawable.ic_logo, title = "Manzana", subtitle = "Thö", category = "Alimentos"),
            // Agrega más elementos dinámicos según tus categorías...
        )
    }

    override suspend fun getCategories(): List<AprendeCategory> {
        return listOf(
            AprendeCategory("todo", "Todo (Todas las opciones)", R.drawable.ic_logo),
            AprendeCategory("Alimentos", "Alimentos", R.drawable.ic_logo),
            AprendeCategory("Familia", "Familia", R.drawable.ic_logo),
            AprendeCategory("Colores", "Colores", R.drawable.ic_logo),
            AprendeCategory("Números", "Números", R.drawable.ic_logo),
            AprendeCategory("Objetos", "Objetos", R.drawable.ic_logo)
        )
    }
}