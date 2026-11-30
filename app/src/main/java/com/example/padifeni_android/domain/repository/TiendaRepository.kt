package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.TiendaItem

/**
 * Contrato para gestionar el catálogo de tienda, compras e inventario equipado.
 */
interface TiendaRepository {
    /** Obtiene el catálogo de artículos de tienda. */
    suspend fun getTiendaItems(forceRefresh: Boolean = false): List<TiendaItem>
    /** Obtiene el saldo de monedas disponible del usuario. */
    suspend fun getPuntosDisponibles(forceRefresh: Boolean = false): String
    /** Compra el artículo identificado por [itemId] y actualiza el estado local. */
    suspend fun comprarItem(itemId: String)
    /** Equipa el artículo adquirido identificado por [itemId]. */
    suspend fun equiparItem(itemId: String)
    /** Devuelve el nombre legible del artículo equipado o `"Ninguno"`. */
    suspend fun getEquippedItemName(): String
    /** Limpia la caché local de tienda. */
    suspend fun clearCache()
}