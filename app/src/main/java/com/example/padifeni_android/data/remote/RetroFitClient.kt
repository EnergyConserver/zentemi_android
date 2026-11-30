// Archivo: com/example/padifeni_android.data.remote/RetrofitClient.kt
package com.example.padifeni_android.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Proveedor singleton de Retrofit y OkHttp configurado contra el backend de Zentemi (`api.padifeni.app`).
 */
object RetrofitClient {
    /** URL base de los servicios REST y punto de partida para construir la URL WebSocket. */
    const val BASE_URL = "https://api.padifeni.app/"

    /** Servicio Retrofit perezoso con [AuthInterceptor], logging HTTP y timeouts de 30 segundos. */
    val apiService: ZentemiApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor { SessionManager.getToken() })
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ZentemiApiService::class.java)
    }
}