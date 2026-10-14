package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.repository.AprendeRepository

class GetAprendeItemsUseCase(private val repository: AprendeRepository) {
    suspend operator fun invoke(): List<AprendeItem> {
        return repository.getAprendeItems()
    }
}