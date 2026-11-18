package com.example.padifeni_android.domain.model

data class AprendeItem(
    val id: Int,
    val imageRes: Int,
    val title: String,
    val subtitle: String,
    val category: String
)

data class AprendeCategory(
    val id: String,
    val name: String,
    val iconRes: Int
)