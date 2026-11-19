// Archivo: com/example/padifeni_android.data.remote/SessionManager.kt
package com.example.padifeni_android.data.remote

import io.github.jan.supabase.auth.auth

object SessionManager {
    private var cachedToken: String? = null

    fun setToken(token: String?) {
        cachedToken = token
    }

    fun getToken(): String? {
        // Si no está en memoria, intentamos recuperarlo de la sesión de Supabase de manera global
        return cachedToken ?: runCatching {
            kotlinx.coroutines.runBlocking {
                SupabaseClientInstance.client.auth.loadFromStorage()
                SupabaseClientInstance.client.auth.currentSessionOrNull()?.accessToken
            }
        }.getOrNull()
    }
}