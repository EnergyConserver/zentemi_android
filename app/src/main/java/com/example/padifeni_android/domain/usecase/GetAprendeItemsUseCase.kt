package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.repository.AprendeRepository

class GetAprendeItemsUseCase(private val repository: AprendeRepository) {
    suspend operator fun invoke(forceRefresh: Boolean = false): List<AprendeItem> {
        return repository.getAprendeItems(forceRefresh)
    }

    suspend fun clearCache() {
        repository.clearCache()
    }
}