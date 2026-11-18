package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.data.remote.SupabaseClientInstance
import com.example.padifeni_android.data.remote.ZentemiApiService
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel(
    private val apiService: ZentemiApiService,
    private val saveTokenLocally: suspend (String) -> Unit
) : ViewModel() {

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    fun login(correo: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // 1. Autenticación oficial con el SDK de Supabase Auth
                SupabaseClientInstance.client.auth.signInWith(Email) {
                    email = correo
                    this.password = password
                }

                // 2. Obtenemos la sesión actual y extraemos el token real (JWT)
                val session = SupabaseClientInstance.client.auth.currentSessionOrNull()
                val realToken = session?.accessToken ?: throw Exception("No se pudo obtener la sesión")

                saveTokenLocally(realToken)
                apiService.bootstrapAccount()
                _isLoading.value = false
                onSuccess()

            } catch (e: HttpException) {
                _isLoading.value = false
                _errorMessage.value = "Error del servidor (${e.code()})"
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = e.localizedMessage ?: "Correo o contraseña incorrectos"
            }
        }
    }
}