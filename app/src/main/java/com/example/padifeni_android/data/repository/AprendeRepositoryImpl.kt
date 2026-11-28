package com.example.padifeni_android.data.repository

import com.example.padifeni_android.R
import com.example.padifeni_android.data.local.AprendeCacheManager
import com.example.padifeni_android.data.local.LocalMediaRepository
import com.example.padifeni_android.data.remote.ZentemiApiService
import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.repository.AprendeRepository

class AprendeRepositoryImpl(
    private val apiService: ZentemiApiService,
    private val mediaRepository: LocalMediaRepository,
    private val cacheManager: AprendeCacheManager
) : AprendeRepository {

    override suspend fun getAprendeItems(forceRefresh: Boolean): List<AprendeItem> {
        if (!forceRefresh && cacheManager.hasCachedItems()) {
            val cached = cacheManager.loadItems()
            if (cached.isNotEmpty()) {
                return cached
            }
        }

        return try {
            val remoteItems = apiService.getAllLearningContent() // GET /v1/learning/[cite: 5, 6]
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
            AprendeCategory("Familia", "Familia", R.drawable.ic_logo),
            AprendeCategory("Colores", "Colores", R.drawable.ic_logo),
            AprendeCategory("Números", "Números", R.drawable.ic_logo),
            AprendeCategory("Objetos", "Objetos", R.drawable.ic_logo),
            AprendeCategory("Cuerpo", "Cuerpo", R.drawable.ic_logo),
            AprendeCategory("Ropa y accesorios", "Ropa y accesorios", R.drawable.ic_logo),
            AprendeCategory("Saludos", "Saludos", R.drawable.ic_logo),
            AprendeCategory("Verbos", "Verbos", R.drawable.ic_logo),
            AprendeCategory("Clima", "Clima", R.drawable.ic_logo),
            AprendeCategory("Artículos", "Artículos", R.drawable.ic_logo)
        )
    }

    override suspend fun clearCache() {
        cacheManager.clearCache()
    }

    private fun mapSectionToCategory(section: String): String {
        return when (section.lowercase()) {
            "food", "fruits_vegetables_plants" -> "Alimentos"
            "kinship" -> "Familia"
            "adjectives_colors" -> "Colores"
            "numbers" -> "Números"
            "objects" -> "Objetos"
            "body" -> "Cuerpo"
            "clothing_accessories" -> "Ropa y accesorios"
            "greetings" -> "Saludos"
            "verbs" -> "Verbos"
            "weather" -> "Clima"
            "articles" -> "Artículos"
            else -> "Objetos"
        }
    }
}