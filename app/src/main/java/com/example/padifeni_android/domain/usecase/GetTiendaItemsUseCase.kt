package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.domain.repository.TiendaRepository

/**
 * Caso de uso que agrupa las operaciones de consulta, compra, equipación y caché de la Tienda.
 *
 * @property repository Repositorio de tienda e inventario.
 */
class GetTiendaDataUseCase(private val repository: TiendaRepository) {
    /** Obtiene la lista de artículos de la tienda. */
    suspend fun getItems(forceRefresh: Boolean = false): List<TiendaItem> =
        repository.getTiendaItems(forceRefresh)

    /** Obtiene el saldo de puntos/monedas disponible del usuario. */
    suspend fun getPuntos(forceRefresh: Boolean = false): String =
        repository.getPuntosDisponibles(forceRefresh)

    /** Ejecuta la compra del artículo [itemId]. */
    suspend fun comprarItem(itemId: String) =
        repository.comprarItem(itemId)

    /** Equipa el artículo adquirido [itemId]. */
    suspend fun equiparItem(itemId: String) =
        repository.equiparItem(itemId)

    /** Borra la caché local de la tienda. */
    suspend fun clearCache() =
        repository.clearCache()
}