package com.example.padifeni_android.data.repository

import com.example.padifeni_android.data.datasource.AuthLocalDataSource
import com.example.padifeni_android.data.datasource.AuthRemoteDataSource
import com.example.padifeni_android.data.dto.VerifyRequestDto
import com.example.padifeni_android.domain.model.VerificationResult
import com.example.padifeni_android.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: AuthLocalDataSource
) : AuthRepository {
    override suspend fun registerUser(nombre: String, correo: String, password: String): Result<Unit> {
        return Result.success(Unit) // Lógica de registro previa
    }

    override suspend fun verifyCode(correo: String, code: String): Result<VerificationResult> {
        return try {
            val response = remoteDataSource.verifyCode(VerifyRequestDto(correo, code))
            if (response.success) {
                localDataSource.setLoggedIn(true)
            }
            Result.success(VerificationResult(success = response.success, message = response.message))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resendCode(correo: String): Result<Unit> {
        return Result.success(Unit)
    }

    override val isLoggedIn: Flow<Boolean> = localDataSource.isLoggedIn

    override suspend fun setSessionActive(active: Boolean) {
        localDataSource.setLoggedIn(active)
    }
}