package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.VerificationResult
import com.example.padifeni_android.domain.repository.AuthRepository

class VerifyCodeUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(correo: String, code: String): Result<VerificationResult> {
        return repository.verifyCode(correo, code)
    }
}