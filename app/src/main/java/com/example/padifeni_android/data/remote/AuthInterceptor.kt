package com.example.padifeni_android.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor de OkHttp que inyecta la cabecera `Authorization: Bearer <token>` (cuando hay sesión)
 * y `Accept: application/json` en todas las peticiones REST hacia el backend.
 *
 * @property getToken Proveedor síncrono del JWT actual.
 */
class AuthInterceptor(private val getToken: () -> String?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = getToken()

        val requestWithAuth = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()
        } else {
            originalRequest.newBuilder()
                .header("Accept", "application/json")
                .build()
        }

        return chain.proceed(requestWithAuth)
    }
}