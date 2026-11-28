package com.example.padifeni_android.data.remote

import io.github.jan.supabase.auth.auth

object SessionManager {
    private var cachedToken: String? = null

    fun setToken(token: String?) {
        cachedToken = token
    }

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