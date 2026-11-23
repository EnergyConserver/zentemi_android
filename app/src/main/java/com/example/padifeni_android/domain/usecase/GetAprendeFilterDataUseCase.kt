package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.repository.AprendeRepository

class GetAprendeFilterDataUseCase(private val repository: AprendeRepository) {
    suspend fun getItems(forceRefresh: Boolean = false): List<AprendeItem> =
        repository.getAprendeItems(forceRefresh)

    suspend fun getCategories(): List<AprendeCategory> =
        repository.getCategories()

    suspend fun clearCache() =
        repository.clearCache()
}