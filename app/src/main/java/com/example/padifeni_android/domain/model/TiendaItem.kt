package com.example.padifeni_android.domain.model

import androidx.annotation.DrawableRes

/**
 * Artículo personalizable disponible en la Tienda (fondo de carta de respuesta).
 *
 * @property id Identificador del artículo en el backend.
 * @property imageRes Recurso drawable local resuelto a partir de [asset].
 * @property title Título mostrado en el botón de la tarjeta (incluye costo si no está adquirido).
 * @property price Costo en monedas del artículo.
 * @property asset Nombre del archivo de recurso devuelto por la API.
 * @property owned Indica si el usuario ya compró el artículo.
 * @property isEquipped Indica si este diseño está equipado actualmente para las partidas.
 */
data class TiendaItem(
    val id: String,
    @DrawableRes val imageRes: Int,
    val title: String,
    val price: Int,
    val asset: String = "",
    val owned: Boolean = false,
    val isEquipped: Boolean = false
)