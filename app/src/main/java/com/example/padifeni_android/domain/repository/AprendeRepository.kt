package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem

interface AprendeRepository {
    suspend fun getAprendeItems(forceRefresh: Boolean = false): List<AprendeItem>
    suspend fun getCategories(): List<AprendeCategory>
    suspend fun clearCache()
}