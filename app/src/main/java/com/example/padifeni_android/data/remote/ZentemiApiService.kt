package com.example.padifeni_android.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// DTOs que coinciden con los modelos de respuesta del backend en Go
data class AccountDto(
    val id: String,
    val name: String?,
    val email: String?,
    @SerializedName("total_score") val totalScore: Int,
    val coins: Int,
    @SerializedName("created_at") val createdAt: String
)

data class LearningItemDto(
    val id: String,
    val spanish: String,
    val yuhmu: String,
    @SerializedName("content_section") val contentSection: String
)

data class CreateGameSessionRequest(
    @SerializedName("host_id") val hostId: String,
    val difficulty: String,
    @SerializedName("selected_sections") val selectedSections: List<String>
)

data class CreateGameSessionResponse(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("join_code") val joinCode: String
)

data class StoreItemDto(
    val id: String,
    val name: String,
    val asset: String,
    val cost: Int,
    val owned: Boolean = false,
    @SerializedName("is_equipped") val isEquipped: Boolean = false
)

data class InventoryActionDto(
    val id: String,
    val name: String,
    val asset: String,
    val cost: Int,
    @SerializedName("acquired_at") val acquiredAt: String? = null,
    @SerializedName("is_equipped") val isEquipped: Boolean = false
)

interface ZentemiApiService {

    @GET("health")
    suspend fun checkHealth(): Map<String, String>

    @GET("v1/account")
    suspend fun getAccount(): AccountDto

    @POST("v1/account/bootstrap")
    suspend fun bootstrapAccount(): AccountDto

    @GET("v1/learning/")
    suspend fun getAllLearningContent(): List<LearningItemDto>

    @GET("v1/learning/sections")
    suspend fun getLearningContentBySections(
        @Query("sections") sections: String
    ): List<LearningItemDto>

    @POST("v1/gamesession/")
    suspend fun createGameSession(
        @Body request: CreateGameSessionRequest
    ): CreateGameSessionResponse

    @GET("v1/inventory")
    suspend fun getInventoryItems(): List<InventoryActionDto>

    @GET("v1/store")
    suspend fun getStoreItems(): List<StoreItemDto>

    @POST("v1/store/{itemID}/purchase")
    suspend fun purchaseStoreItem(
        @Path("itemID") itemId: String
    ): InventoryActionDto

    @PUT("v1/inventory/{itemID}/equip")
    suspend fun equipInventoryItem(
        @Path("itemID") itemId: String
    ): InventoryActionDto
}