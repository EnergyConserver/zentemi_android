package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem

/**
 * Contrato de acceso al catálogo de vocabulario y categorías del módulo Aprende.
 */
interface AprendeRepository {
    /** Obtiene la lista de términos, usando caché local salvo que [forceRefresh] sea `true`. */
    suspend fun getAprendeItems(forceRefresh: Boolean = false): List<AprendeItem>
    /** Devuelve las categorías temáticas disponibles para filtrado. */
    suspend fun getCategories(): List<AprendeCategory>
    /** Elimina la caché local de vocabulario. */
    suspend fun clearCache()
}