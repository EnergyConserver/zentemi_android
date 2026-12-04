package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.core.LoadingStateManager
import com.example.padifeni_android.data.remote.RetrofitClient
import com.example.padifeni_android.data.remote.SessionManager
import com.example.padifeni_android.data.remote.SupabaseClientInstance
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import retrofit2.HttpException

/**
 * ViewModel encargado del flujo de inicio de sesión mediante Supabase Auth
 * y la sincronización inicial de cuenta contra el backend Go (`bootstrapAccount`).
 *
 * @property saveTokenLocally Callback suspendido para persistir el estado autenticado localmente.
 */
class LoginViewModel(
    private val saveTokenLocally: suspend (String) -> Unit
) : ViewModel() {

    private val _isLoading = mutableStateOf(false)
    /** Indica si hay una operación de autenticación en curso. */
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    /** Mensaje de error legible para mostrar en la pantalla de login. */
    val errorMessage: State<String?> = _errorMessage

    /**
     * Autentica con [correo] y [password] en Supabase, almacena el JWT en [SessionManager],
     * sincroniza la cuenta en el backend y ejecuta [onSuccess] si todo concluye correctamente.
     */
    fun login(correo: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                LoadingStateManager.perform("Iniciando sesión...") {
                    SupabaseClientInstance.client.auth.signInWith(Email) {
                        email = correo
                        this.password = password
                    }

                    val session = SupabaseClientInstance.client.auth.currentSessionOrNull()
                    val realToken = session?.accessToken ?: throw Exception("No se pudo obtener la sesión")

                    SessionManager.setToken(realToken)

                    RetrofitClient.apiService.bootstrapAccount()

                    saveTokenLocally(realToken)
                }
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