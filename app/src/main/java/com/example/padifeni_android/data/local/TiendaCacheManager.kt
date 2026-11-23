package com.example.padifeni_android.data.local

import android.content.Context
import com.example.padifeni_android.domain.model.TiendaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class TiendaCacheData(
    val puntos: String,
    val items: List<TiendaItem>
)

class TiendaCacheManager(
    private val context: Context
) {
    private val cacheFile: File
        get() = File(context.filesDir, "tienda_cache.json")

    suspend fun hasCache(): Boolean = withContext(Dispatchers.IO) {
        cacheFile.exists() && cacheFile.length() > 0L
    }

    suspend fun saveTienda(puntos: String, items: List<TiendaItem>) = withContext(Dispatchers.IO) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("imageRes", item.imageRes)
                    put("title", item.title)
                    put("price", item.price)
                    put("asset", item.asset)
                    put("owned", item.owned)
                    put("isEquipped", item.isEquipped)
                }
            )
        }
        val root = JSONObject().apply {
            put("puntos", puntos)
            put("items", arr)
        }
        cacheFile.writeText(root.toString(), Charsets.UTF_8)
    }

    suspend fun loadTienda(): TiendaCacheData? = withContext(Dispatchers.IO) {
        if (!cacheFile.exists() || cacheFile.length() == 0L) return@withContext null

        try {
            val root = JSONObject(cacheFile.readText(Charsets.UTF_8))
            val puntos = root.optString("puntos", "0")
            val arr = root.optJSONArray("items") ?: JSONArray()
            val items = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        TiendaItem(
                            id = obj.optString("id", ""),
                            imageRes = obj.optInt("imageRes", 0),
                            title = obj.optString("title", ""),
                            price = obj.optInt("price", 0),
                            asset = obj.optString("asset", ""),
                            owned = obj.optBoolean("owned", false),
                            isEquipped = obj.optBoolean("isEquipped", false)
                        )
                    )
                }
            }
            TiendaCacheData(puntos = puntos, items = items)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }
}