package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.usecase.VerifyCodeUseCase
import kotlinx.coroutines.launch

class VerifyViewModel(
    private val verifyCodeUseCase: VerifyCodeUseCase
) : ViewModel() {

    // Estado para los 6 dígitos individuales o combinados
    private val _code = mutableStateOf("")
    val code: State<String> = _code

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    fun onCodeChanged(newCode: String) {
        if (newCode.length <= 6) {
            _code.value = newCode
        }
    }

    fun verifyCode(correo: String, onSuccess: () -> Unit) {
        if (_code.value.length < 6) {
            _errorMessage.value = "Ingresa los 6 dígitos completos"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = verifyCodeUseCase(correo, _code.value)
            _isLoading.value = false

            result.fold(
                onSuccess = { verificationResult ->
                    if (verificationResult.success) {
                        onSuccess()
                    } else {
                        _errorMessage.value = verificationResult.message ?: "Código incorrecto"
                    }
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "Error de conexión"
                }
            )
        }
    }
}