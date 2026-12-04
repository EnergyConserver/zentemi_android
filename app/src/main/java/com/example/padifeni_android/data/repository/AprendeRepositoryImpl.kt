package com.example.padifeni_android.data.repository

import com.example.padifeni_android.R
import com.example.padifeni_android.data.local.AprendeCacheManager
import com.example.padifeni_android.data.local.LocalMediaRepository
import com.example.padifeni_android.data.remote.ZentemiApiService
import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.repository.AprendeRepository

/**
 * Implementación de [AprendeRepository] con estrategia offline-first respaldada por [AprendeCacheManager]
 * y resolución local de imágenes y audios mediante [LocalMediaRepository].
 */
class AprendeRepositoryImpl(
    private val apiService: ZentemiApiService,
    private val mediaRepository: LocalMediaRepository,
    private val cacheManager: AprendeCacheManager
) : AprendeRepository {

    /**
     * Devuelve los términos del catálogo desde caché o desde `GET v1/learning/`,
     * utilizando la caché local como respaldo en caso de error de red.
     */
    override suspend fun getAprendeItems(forceRefresh: Boolean): List<AprendeItem> {
        if (!forceRefresh && cacheManager.hasCachedItems()) {
            val cached = cacheManager.loadItems()
            if (cached.isNotEmpty()) {
                return cached
            }
        }

        return try {
            val remoteItems = apiService.getAllLearningContent()
            val mapped = remoteItems.map { dto ->
                val resolvedImage = mediaRepository.imageId(dto.id) ?: R.drawable.ic_logo
                val resolvedAudio = mediaRepository.audioId(dto.id)

                AprendeItem(
                    id = dto.id,
                    imageRes = resolvedImage,
                    audioRes = resolvedAudio,
                    title = dto.yuhmu,
                    subtitle = dto.spanish,
                    category = mapSectionToCategory(dto.contentSection),
                    contentSection = dto.contentSection
                )
            }
            cacheManager.saveItems(mapped)
            mapped
        } catch (e: Exception) {
            val fallback = cacheManager.loadItems()
            if (fallback.isNotEmpty()) fallback else throw e
        }
    }

    override suspend fun getCategories(): List<AprendeCategory> {
        return listOf(
            AprendeCategory("todo", "Todo (Todas las opciones)", R.drawable.ic_logo),
            AprendeCategory("Alimentos", "Alimentos", R.drawable.ic_logo),
            AprendeCategory("Frutas y plantas", "Frutas y plantas", R.drawable.ic_logo),
            AprendeCategory("Animales", "Animales", R.drawable.ic_logo),
            AprendeCategory("Familia", "Familia", R.drawable.ic_logo),
            AprendeCategory("Adjetivos/Colores", "Adjetivos/Colores", R.drawable.ic_logo),
            AprendeCategory("Números", "Números", R.drawable.ic_logo),
            AprendeCategory("Objetos", "Objetos", R.drawable.ic_logo),
            AprendeCategory("Cuerpo", "Cuerpo", R.drawable.ic_logo),
            AprendeCategory("Clima", "Clima", R.drawable.ic_logo)
        )
    }

    override suspend fun clearCache() {
        cacheManager.clearCache()
    }

    internal companion object {
        /** Traduce el slug `content_section` del backend a la etiqueta de categoría usada en la UI. */
        fun mapSectionToCategory(section: String): String {
            return when (section.lowercase()) {
                "food" -> "Alimentos"
                "fruits_vegetables_plants" -> "Frutas y plantas"
                "animals" -> "Animales"
                "kinship" -> "Familia"
                "adjectives_colors" -> "Adjetivos/Colores"
                "numbers" -> "Números"
                "objects" -> "Objetos"
                "body" -> "Cuerpo"
                "weather" -> "Clima"
                else -> "Objetos"
            }
        }
    }
}