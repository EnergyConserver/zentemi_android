package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.PerfilUser
import com.example.padifeni_android.domain.usecase.GetPerfilDataUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PerfilViewModel(
    private val getPerfilDataUseCase: GetPerfilDataUseCase
) : ViewModel() {

    private val _perfil = mutableStateOf<PerfilUser?>(null)
    val perfil: State<PerfilUser?> = _perfil

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    fun loadPerfilData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val data = try {
                    getPerfilDataUseCase(forceRefresh)
                } catch (_: Exception) {
                    delay(600)
                    getPerfilDataUseCase(forceRefresh)
                }
                _perfil.value = data
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Error al cargar el perfil"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onSessionLoggedOut() {
        viewModelScope.launch {
            getPerfilDataUseCase.clearCache()
            _perfil.value = null
            _errorMessage.value = null
        }
    }
}