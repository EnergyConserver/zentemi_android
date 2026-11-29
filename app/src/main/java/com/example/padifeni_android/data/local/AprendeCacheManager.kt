package com.example.padifeni_android.data.local

import android.content.Context
import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.AprendeItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class AprendeCacheManager(
    private val context: Context,
    private val mediaRepository: LocalMediaRepository
) {
    private companion object {
        const val SCHEMA_VERSION = 3
    }

    private val cacheFile: File
        get() = File(context.filesDir, "aprende_cache.json")

    suspend fun hasCachedItems(): Boolean = withContext(Dispatchers.IO) {
        if (!cacheFile.exists() || cacheFile.length() == 0L) return@withContext false
        loadItems().isNotEmpty()
    }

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

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }
}