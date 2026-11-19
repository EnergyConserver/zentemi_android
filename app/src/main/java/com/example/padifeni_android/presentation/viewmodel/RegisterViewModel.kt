package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.data.remote.RetrofitClient
import com.example.padifeni_android.data.remote.SessionManager
import com.example.padifeni_android.data.remote.SupabaseClientInstance
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import retrofit2.HttpException

class RegisterViewModel(
    private val saveSessionLocally: suspend (String) -> Unit
) : ViewModel() {

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    fun register(
        nombre: String,
        correo: String,
        password: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // 1. Registro en Supabase Auth guardando el nombre en metadata
                SupabaseClientInstance.client.auth.signUpWith(Email) {
                    email = correo.trim()
                    this.password = password
                    data = buildJsonObject {
                        put("name", nombre.trim())
                    }
                }

                // 2. Recuperamos la sesión y el JWT (si tu proyecto de Supabase tiene confirmación
                // por correo desactivada, viene sesión directa; si no, hacemos signInWith para obtenerla)
                var session = SupabaseClientInstance.client.auth.currentSessionOrNull()
                if (session == null) {
                    SupabaseClientInstance.client.auth.signInWith(Email) {
                        email = correo.trim()
                        this.password = password
                    }
                    session = SupabaseClientInstance.client.auth.currentSessionOrNull()
                }

                val realToken = session?.accessToken
                    ?: throw Exception("No se pudo obtener la sesión tras el registro")

                // 3. Guardamos token en memoria global y llamamos al bootstrap del backend en Go
                SessionManager.setToken(realToken)
                RetrofitClient.apiService.bootstrapAccount()

                // 4. Solo si todo salió bien, persistimos la sesión local y avanzamos
                saveSessionLocally(realToken)
                _isLoading.value = false
                onSuccess(correo.trim())

            } catch (e: HttpException) {
                SessionManager.setToken(null)
                _isLoading.value = false
                _errorMessage.value = "Error del servidor (${e.code()})"
            } catch (e: Exception) {
                SessionManager.setToken(null)
                _isLoading.value = false
                val msg = e.localizedMessage.orEmpty()
                _errorMessage.value = when {
                    msg.contains("already registered", ignoreCase = true) ||
                            msg.contains("already exists", ignoreCase = true) ||
                            msg.contains("User already registered", ignoreCase = true) ->
                        "Este correo ya está registrado"
                    msg.isNotBlank() -> msg
                    else -> "No se pudo crear la cuenta"
                }
            }
        }
    }
}