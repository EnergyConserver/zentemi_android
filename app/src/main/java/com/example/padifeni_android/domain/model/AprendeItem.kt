package com.example.padifeni_android.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

data class AprendeItem(
    val id: String,
    @DrawableRes val imageRes: Int,
    @RawRes val audioRes: Int? = null,
    val title: String,
    val subtitle: String,
    val category: String,
    val contentSection: String = ""
)

data class AprendeCategory(
    val id: String,
    val name: String,
    @DrawableRes val iconRes: Int
)