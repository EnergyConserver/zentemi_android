package com.example.padifeni_android.data.repository

import android.content.Context
import com.example.padifeni_android.R
import com.example.padifeni_android.data.local.TiendaCacheManager
import com.example.padifeni_android.data.remote.StoreItemDto
import com.example.padifeni_android.data.remote.ZentemiApiService
import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.domain.repository.TiendaRepository

/**
 * Implementación de [TiendaRepository] que gestiona el catálogo de diseños de cartas,
 * saldo de monedas, compras, equipación y resolución de drawables locales.
 */
class TiendaRepositoryImpl(
    private val context: Context,
    private val apiService: ZentemiApiService,
    private val cacheManager: TiendaCacheManager
) : TiendaRepository {

    /** Obtiene los artículos de `GET v1/store` con caché en [TiendaCacheManager]. */
    override suspend fun getTiendaItems(forceRefresh: Boolean): List<TiendaItem> {
        if (!forceRefresh && cacheManager.hasCache()) {
            cacheManager.loadTienda()?.let { cached ->
                if (cached.items.isNotEmpty()) return cached.items
            }
        }

        val result: List<TiendaItem> = try {
            val remoteItems = apiService.getStoreItems()
            val mapped = remoteItems.map { dto -> dto.toDomain() }
            val currentPuntos = cacheManager.loadTienda()?.puntos ?: "0"
            cacheManager.saveTienda(currentPuntos, mapped)
            mapped
        } catch (e: Exception) {
            val fallback = cacheManager.loadTienda()?.items.orEmpty()
            if (fallback.isNotEmpty()) fallback else throw e
        }
        return result
    }

    override suspend fun getPuntosDisponibles(forceRefresh: Boolean): String {
        if (!forceRefresh && cacheManager.hasCache()) {
            cacheManager.loadTienda()?.let { return it.puntos }
        }

        val puntos: String = try {
            val account = apiService.getAccount()
            val value = account.coins.toString()
            val currentItems = cacheManager.loadTienda()?.items.orEmpty()
            cacheManager.saveTienda(value, currentItems)
            value
        } catch (e: Exception) {
            val fallback = cacheManager.loadTienda()?.puntos
            fallback ?: throw e
        }
        return puntos
    }

    /** Compra el artículo [itemId] en el servidor y refresca catálogo y monedas en caché. */
    override suspend fun comprarItem(itemId: String) {
        apiService.purchaseStoreItem(itemId)
        val updatedItems = apiService.getStoreItems().map { dto -> dto.toDomain() }
        val updatedCoins = apiService.getAccount().coins.toString()
        cacheManager.saveTienda(updatedCoins, updatedItems)
    }

    /** Equipa el artículo [itemId] en el servidor y sincroniza el catálogo en caché. */
    override suspend fun equiparItem(itemId: String) {
        apiService.equipInventoryItem(itemId)
        val updatedItems = apiService.getStoreItems().map { dto -> dto.toDomain() }
        val currentCoins = cacheManager.loadTienda()?.puntos ?: "0"
        cacheManager.saveTienda(currentCoins, updatedItems)
    }

    /** Elimina los datos cacheados de la tienda. */
    override suspend fun clearCache() {
        cacheManager.clearCache()
    }

    /** Obtiene el título limpio del artículo equipado actualmente o `"Ninguno"`. */
    override suspend fun getEquippedItemName(): String {
        val currentItems = try {
            getTiendaItems(forceRefresh = false)
        } catch (_: Exception) {
            emptyList()
        }
        val equipped = currentItems.firstOrNull { it.isEquipped } ?: return "Ninguno"
        return equipped.title
            .removeSuffix(" (Equipado)")
            .removeSuffix(" (Adquirido)")
            .trim()
            .ifBlank { "Ninguno" }
    }

    /**
     * Resuelve el identificador `R.drawable.*` del diseño de carta equipado para usarlo
     * como fondo en las partidas, o `null` si no hay uno personalizado válido.
     */
    suspend fun getEquippedCardDrawableRes(forceRefresh: Boolean = false): Int? {
        val items = try {
            getTiendaItems(forceRefresh = forceRefresh)
        } catch (_: Exception) {
            emptyList()
        }
        val equipped = items.firstOrNull { it.isEquipped } ?: return null
        val baseName = equipped.asset.substringBeforeLast(".").lowercase()
        val resId = context.resources.getIdentifier(baseName, "drawable", context.packageName)
        return if (resId != 0 && resId != R.drawable.ic_logo) resId else null
    }

    private fun StoreItemDto.toDomain(): TiendaItem {
        val baseName = asset.substringBeforeLast(".").lowercase()
        val resId = context.resources.getIdentifier(baseName, "drawable", context.packageName)
        val resolvedDrawable = if (resId != 0) resId else R.drawable.ic_logo

        return TiendaItem(
            id = id,
            imageRes = resolvedDrawable,
            title = if (owned) name else "$name ${cost}P",
            price = cost,
            asset = asset,
            owned = owned,
            isEquipped = isEquipped
        )
    }
}