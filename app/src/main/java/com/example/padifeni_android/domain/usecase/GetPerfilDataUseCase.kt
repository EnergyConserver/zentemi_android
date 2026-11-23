package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.PerfilUser
import com.example.padifeni_android.domain.repository.PerfilRepository

class GetPerfilDataUseCase(private val repository: PerfilRepository) {
    suspend operator fun invoke(forceRefresh: Boolean = false): PerfilUser {
        return repository.getPerfilData(forceRefresh)
    }

    suspend fun clearCache() {
        repository.clearCache()
    }
}