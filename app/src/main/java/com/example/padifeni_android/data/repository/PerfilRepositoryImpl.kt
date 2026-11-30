package com.example.padifeni_android.data.repository

import com.example.padifeni_android.data.local.PerfilCacheManager
import com.example.padifeni_android.data.remote.ZentemiApiService
import com.example.padifeni_android.domain.model.PerfilUser
import com.example.padifeni_android.domain.repository.PerfilRepository
import com.example.padifeni_android.domain.repository.TiendaRepository

/**
 * Implementación de [PerfilRepository] con caché local en [PerfilCacheManager].
 * Combina los datos de `GET v1/account` con el nombre del artículo equipado obtenido de [TiendaRepository].
 */
class PerfilRepositoryImpl(
    private val apiService: ZentemiApiService,
    private val cacheManager: PerfilCacheManager,
    private val tiendaRepository: TiendaRepository? = null
) : PerfilRepository {

    /**
     * Carga el perfil desde caché (si `!forceRefresh`) o desde el servidor,
     * recurriendo a la caché local ante fallos de red.
     */
    override suspend fun getPerfilData(forceRefresh: Boolean): PerfilUser {
        if (!forceRefresh && cacheManager.hasCachedProfile()) {
            val cached = cacheManager.loadProfile()
            if (cached != null) {
                return cached
            }
        }

        val equippedName = try {
            tiendaRepository?.getEquippedItemName() ?: "Ninguno"
        } catch (_: Exception) {
            cacheManager.loadProfile()?.articuloEquipado ?: "Ninguno"
        }

        val perfil: PerfilUser = try {
            val account = apiService.getAccount()
            val mapped = PerfilUser(
                nombre = account.name ?: account.email ?: "Usuario PadiFeni",
                miembroDesde = if (account.createdAt.length >= 10) account.createdAt.take(10) else "Reciente",
                puntajeTotal = account.totalScore.toString(),
                monedas = account.coins.toString(),
                articuloEquipado = equippedName
            )
            cacheManager.saveProfile(mapped)
            mapped
        } catch (e: Exception) {
            val fallback = cacheManager.loadProfile()
            fallback ?: throw e
        }

        return perfil
    }

    override suspend fun clearCache() {
        cacheManager.clearCache()
    }
}