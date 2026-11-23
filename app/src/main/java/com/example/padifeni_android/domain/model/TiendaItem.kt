package com.example.padifeni_android.domain.model

import androidx.annotation.DrawableRes

data class TiendaItem(
    val id: String,
    @DrawableRes val imageRes: Int,
    val title: String,
    val price: Int,
    val asset: String = "",
    val owned: Boolean = false,
    val isEquipped: Boolean = false
)