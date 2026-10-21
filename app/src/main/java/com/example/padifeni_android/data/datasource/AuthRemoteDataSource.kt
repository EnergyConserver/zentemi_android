package com.example.padifeni_android.data.datasource

import com.example.padifeni_android.data.dto.VerifyRequestDto
import com.example.padifeni_android.data.dto.VerifyResponseDto

class AuthRemoteDataSource {
    suspend fun verifyCode(request: VerifyRequestDto): VerifyResponseDto {
        kotlinx.coroutines.delay(1000)
        return VerifyResponseDto(success = true, message = "Código verificado con éxito")
    }
}