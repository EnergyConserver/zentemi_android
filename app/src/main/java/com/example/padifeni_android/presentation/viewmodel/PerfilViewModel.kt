package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.PerfilUser
import com.example.padifeni_android.domain.usecase.GetPerfilDataUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel que expone y refresca los datos del perfil del usuario autenticado.
 *
 * @property getPerfilDataUseCase Caso de uso para consultar y limpiar el perfil.
 */
class PerfilViewModel(
    private val getPerfilDataUseCase: GetPerfilDataUseCase
) : ViewModel() {

    private val _perfil = mutableStateOf<PerfilUser?>(null)
    /** Datos actuales del perfil o `null` mientras no se hayan cargado. */
    val perfil: State<PerfilUser?> = _perfil

    private val _isLoading = mutableStateOf(false)
    /** Indica si la carga de perfil está en progreso. */
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    /** Mensaje de error si falla la consulta remota sin caché disponible. */
    val errorMessage: State<String?> = _errorMessage

    /** Carga la información del perfil con un reintento automático tras `600 ms` ante fallo. */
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

    /** Borra la caché local y limpia el perfil en memoria tras cerrar sesión. */
    fun onSessionLoggedOut() {
        viewModelScope.launch {
            getPerfilDataUseCase.clearCache()
            _perfil.value = null
            _errorMessage.value = null
        }
    }
}