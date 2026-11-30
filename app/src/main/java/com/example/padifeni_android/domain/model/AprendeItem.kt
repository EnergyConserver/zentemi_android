package com.example.padifeni_android.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

/**
 * Elemento de vocabulario del módulo Aprende en formato Yühmu – Español.
 *
 * @property id Identificador UUID único del término en el backend y en los recursos locales.
 * @property imageRes Identificador de recurso drawable local (`R.drawable.img_<uuid>` o respaldo).
 * @property audioRes Identificador de recurso raw local (`R.raw.audio_<uuid>`) si existe audio empaquetado.
 * @property title Palabra o expresión en lengua Yühmu (Otomí).
 * @property subtitle Traducción o significado en español.
 * @property category Nombre de la categoría legible en la interfaz de usuario.
 * @property contentSection Slug de sección proveniente del backend (por ejemplo `animals`, `food`).
 */
data class AprendeItem(
    val id: String,
    @DrawableRes val imageRes: Int,
    @RawRes val audioRes: Int? = null,
    val title: String,
    val subtitle: String,
    val category: String,
    val contentSection: String = ""
)

/**
 * Categoría temática disponible para filtrar el catálogo de Aprende.
 *
 * @property id Identificador de filtro (`"todo"` o nombre de categoría UI).
 * @property name Nombre visible de la categoría en la pantalla de filtros.
 * @property iconRes Recurso drawable representativo de la categoría.
 */
data class AprendeCategory(
    val id: String,
    val name: String,
    @DrawableRes val iconRes: Int
)