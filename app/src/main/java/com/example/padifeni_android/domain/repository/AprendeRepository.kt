package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem

interface AprendeRepository {
    suspend fun getAprendeItems(): List<AprendeItem>
    suspend fun getCategories(): List<AprendeCategory>
}