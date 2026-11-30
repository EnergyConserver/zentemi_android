package com.example.padifeni_android.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** DTO de respuesta de cuenta de usuario (`GET v1/account` y `POST v1/account/bootstrap`). */
data class AccountDto(
    val id: String,
    val name: String?,
    val email: String?,
    @SerializedName("total_score") val totalScore: Int,
    val coins: Int,
    @SerializedName("created_at") val createdAt: String
)

/** DTO de un término de vocabulario español–yühmu devuelto por `v1/learning`. */
data class LearningItemDto(
    val id: String,
    val spanish: String,
    val yuhmu: String,
    @SerializedName("content_section") val contentSection: String
)

/** Cuerpo de petición para crear una sesión de juego (`POST v1/gamesession/`). */
data class CreateGameSessionRequest(
    @SerializedName("host_id") val hostId: String,
    val difficulty: String,
    @SerializedName("selected_sections") val selectedSections: List<String>
)

/** Respuesta con los identificadores de la sesión recién creada. */
data class CreateGameSessionResponse(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("join_code") val joinCode: String
)

/** DTO de un artículo del catálogo de la tienda (`GET v1/store`). */
data class StoreItemDto(
    val id: String,
    val name: String,
    val asset: String,
    val cost: Int,
    val owned: Boolean = false,
    @SerializedName("is_equipped") val isEquipped: Boolean = false
)

/** DTO de respuesta para operaciones de inventario, compra y equipación. */
data class InventoryActionDto(
    val id: String,
    val name: String,
    val asset: String,
    val cost: Int,
    @SerializedName("acquired_at") val acquiredAt: String? = null,
    @SerializedName("is_equipped") val isEquipped: Boolean = false
)

/**
 * Definición Retrofit de los endpoints REST expuestos por el backend en Go de Zentemi.
 */
interface ZentemiApiService {

    /** Verifica el estado de disponibilidad del backend (`GET health`). */
    @GET("health")
    suspend fun checkHealth(): Map<String, String>

    /** Obtiene los datos actuales de la cuenta autenticada. */
    @GET("v1/account")
    suspend fun getAccount(): AccountDto

    /** Crea o sincroniza el registro de cuenta en el backend tras iniciar sesión o registrarse. */
    @POST("v1/account/bootstrap")
    suspend fun bootstrapAccount(): AccountDto

    /** Descarga el catálogo completo de vocabulario español–yühmu. */
    @GET("v1/learning/")
    suspend fun getAllLearningContent(): List<LearningItemDto>

    /** Descarga vocabulario filtrado por una lista separada de [sections]. */
    @GET("v1/learning/sections")
    suspend fun getLearningContentBySections(
        @Query("sections") sections: String
    ): List<LearningItemDto>

    /** Crea una nueva sala de juego multijugador y devuelve su `session_id` y `join_code`. */
    @POST("v1/gamesession/")
    suspend fun createGameSession(
        @Body request: CreateGameSessionRequest
    ): CreateGameSessionResponse

    /** Consulta los artículos adquiridos en el inventario del usuario. */
    @GET("v1/inventory")
    suspend fun getInventoryItems(): List<InventoryActionDto>

    /** Consulta el catálogo completo de la tienda con estado `owned` e `is_equipped`. */
    @GET("v1/store")
    suspend fun getStoreItems(): List<StoreItemDto>

    /** Compra el artículo de tienda indicado por [itemId]. */
    @POST("v1/store/{itemID}/purchase")
    suspend fun purchaseStoreItem(
        @Path("itemID") itemId: String
    ): InventoryActionDto

    /** Equipa el artículo del inventario indicado por [itemId]. */
    @PUT("v1/inventory/{itemID}/equip")
    suspend fun equipInventoryItem(
        @Path("itemID") itemId: String
    ): InventoryActionDto
}