package com.example.padifeni_android.data.remote

import io.github.jan.supabase.auth.auth

/**
 * Gestor global del token JWT de sesión utilizado por las capas REST y WebSocket.
 */
object SessionManager {
    private var cachedToken: String? = null

    /** Actualiza el token JWT cacheado en memoria (`null` para limpiar la sesión). */
    fun setToken(token: String?) {
        cachedToken = token
    }

    /**
     * Obtiene el `accessToken` vigente desde Supabase (cargando almacenamiento y refrescando la sesión)
     * o devuelve [cachedToken] como respaldo si no es posible refrescar en ese momento.
     */
    fun getToken(): String? {
        val fromSupabase = runCatching {
            kotlinx.coroutines.runBlocking {
                val auth = SupabaseClientInstance.client.auth
                if (auth.currentSessionOrNull() == null) {
                    auth.loadFromStorage()
                }
                val session = auth.currentSessionOrNull()
                if (session != null) {
                    runCatching { auth.refreshCurrentSession() }
                    auth.currentSessionOrNull()?.accessToken ?: session.accessToken
                } else {
                    null
                }
            }
        }.getOrNull()

        if (!fromSupabase.isNullOrBlank()) {
            cachedToken = fromSupabase
            return fromSupabase
        }
        return cachedToken
    }
}