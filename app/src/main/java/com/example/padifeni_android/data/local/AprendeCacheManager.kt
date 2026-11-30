package com.example.padifeni_android.data.local

import android.content.Context
import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.AprendeItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Gestor de caché local en JSON (`aprende_cache.json`, versión de esquema 3) para el catálogo de Aprende.
 * Al leer elementos cacheados, resuelve dinámicamente sus recursos locales de imagen y audio.
 *
 * @property context Contexto usado para acceder a `filesDir`.
 * @property mediaRepository Resolutor de recursos multimedia locales por UUID.
 */
class AprendeCacheManager(
    private val context: Context,
    private val mediaRepository: LocalMediaRepository
) {
    private companion object {
        const val SCHEMA_VERSION = 3
    }

    private val cacheFile: File
        get() = File(context.filesDir, "aprende_cache.json")

    /** Indica si existe caché válida y no vacía compatible con [SCHEMA_VERSION]. */
    suspend fun hasCachedItems(): Boolean = withContext(Dispatchers.IO) {
        if (!cacheFile.exists() || cacheFile.length() == 0L) return@withContext false
        loadItems().isNotEmpty()
    }

    /** Serializa y guarda en disco los elementos de vocabulario [items]. */
    suspend fun saveItems(items: List<AprendeItem>) = withContext(Dispatchers.IO) {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("subtitle", item.subtitle)
                put("category", item.category)
                put("contentSection", item.contentSection)
            }
            array.put(obj)
        }

        val root = JSONObject().apply {
            put("version", SCHEMA_VERSION)
            put("items", array)
        }
        cacheFile.writeText(root.toString(), Charsets.UTF_8)
    }

    /** Carga el catálogo desde disco resolviendo sus drawables y audios locales; devuelve lista vacía si falla o cambia la versión. */
    suspend fun loadItems(): List<AprendeItem> = withContext(Dispatchers.IO) {
        if (!cacheFile.exists() || cacheFile.length() == 0L) return@withContext emptyList()

        try {
            val content = cacheFile.readText(Charsets.UTF_8)
            val root = JSONObject(content)
            if (root.optInt("version", 1) != SCHEMA_VERSION) {
                return@withContext emptyList()
            }

            val array = root.optJSONArray("items") ?: return@withContext emptyList()
            val result = mutableListOf<AprendeItem>()

            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                if (id.isBlank()) continue

                val resolvedImage = mediaRepository.imageId(id) ?: R.drawable.ic_logo
                val resolvedAudio = mediaRepository.audioId(id)

                result.add(
                    AprendeItem(
                        id = id,
                        imageRes = resolvedImage,
                        audioRes = resolvedAudio,
                        title = obj.optString("title", ""),
                        subtitle = obj.optString("subtitle", ""),
                        category = obj.optString("category", "Objetos"),
                        contentSection = obj.optString("contentSection", "")
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    /** Elimina el archivo de caché `aprende_cache.json` si existe. */
    suspend fun clearCache() = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }
}