package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.VerificationResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun registerUser(nombre: String, correo: String, password: String): Result<Unit>
    suspend fun verifyCode(correo: String, code: String): Result<VerificationResult>
    suspend fun resendCode(correo: String): Result<Unit>

    val isLoggedIn: Flow<Boolean>
    suspend fun setSessionActive(active: Boolean)
}