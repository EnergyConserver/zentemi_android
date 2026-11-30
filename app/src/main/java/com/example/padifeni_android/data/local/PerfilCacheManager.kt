package com.example.padifeni_android.data.local

import android.content.Context
import com.example.padifeni_android.domain.model.PerfilUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

/**
 * Gestor de caché local en JSON (`perfil_cache.json`) para la información del perfil de usuario.
 *
 * @property context Contexto usado para acceder a `filesDir`.
 */
class PerfilCacheManager(
    private val context: Context
) {
    private val cacheFile: File
        get() = File(context.filesDir, "perfil_cache.json")

    /** Comprueba si existe un perfil guardado localmente. */
    suspend fun hasCachedProfile(): Boolean = withContext(Dispatchers.IO) {
        cacheFile.exists() && cacheFile.length() > 0L
    }

    /** Persiste los datos de [perfil] en `perfil_cache.json`. */
    suspend fun saveProfile(perfil: PerfilUser) = withContext(Dispatchers.IO) {
        val obj = JSONObject().apply {
            put("nombre", perfil.nombre)
            put("miembroDesde", perfil.miembroDesde)
            put("puntajeTotal", perfil.puntajeTotal)
            put("monedas", perfil.monedas)
            put("articuloEquipado", perfil.articuloEquipado)
        }
        cacheFile.writeText(obj.toString(), Charsets.UTF_8)
    }

    /** Lee el perfil almacenado localmente o devuelve `null` si no existe o está corrupto. */
    suspend fun loadProfile(): PerfilUser? = withContext(Dispatchers.IO) {
        if (!cacheFile.exists() || cacheFile.length() == 0L) return@withContext null

        try {
            val content = cacheFile.readText(Charsets.UTF_8)
            val obj = JSONObject(content)
            PerfilUser(
                nombre = obj.optString("nombre", "Usuario PadiFeni"),
                miembroDesde = obj.optString("miembroDesde", "Reciente"),
                puntajeTotal = obj.optString("puntajeTotal", "0"),
                monedas = obj.optString("monedas", "0"),
                articuloEquipado = obj.optString("articuloEquipado", "Ninguno")
            )
        } catch (_: Exception) {
            null
        }
    }

    /** Elimina el archivo `perfil_cache.json` del almacenamiento interno. */
    suspend fun clearCache() = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }
}