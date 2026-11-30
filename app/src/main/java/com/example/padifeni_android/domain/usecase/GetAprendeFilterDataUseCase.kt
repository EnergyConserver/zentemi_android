package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.repository.AprendeRepository

/**
 * Caso de uso que expone la consulta de vocabulario, categorías y limpieza de caché de Aprende.
 *
 * @property repository Repositorio subyacente de Aprende.
 */
class GetAprendeFilterDataUseCase(private val repository: AprendeRepository) {
    /** Recupera los términos del catálogo; si [forceRefresh] es `true`, omite la caché previa. */
    suspend fun getItems(forceRefresh: Boolean = false): List<AprendeItem> =
        repository.getAprendeItems(forceRefresh)

    /** Recupera las categorías disponibles para filtrar el catálogo. */
    suspend fun getCategories(): List<AprendeCategory> =
        repository.getCategories()

    /** Borra los datos cacheados del catálogo de Aprende. */
    suspend fun clearCache() =
        repository.clearCache()
}