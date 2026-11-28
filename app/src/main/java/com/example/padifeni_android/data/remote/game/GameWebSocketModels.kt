package com.example.padifeni_android.data.remote.game

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class WSClientMessage(
    val type: String,
    @SerializedName("request_id") val requestId: String? = null,
    val payload: Any? = null
)

data class WSSubmitAnswerPayload(
    @SerializedName("answer_id") val answerId: String
)

data class WSServerEnvelope(
    val type: String,
    @SerializedName("request_id") val requestId: String? = null,
    val payload: JsonElement? = null,
    val error: WSErrorPayload? = null
)

data class WSErrorPayload(
    val code: String,
    val message: String
)

data class WSConnectedPayload(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("player_id") val playerId: String,
    @SerializedName("join_code") val joinCode: String,
    val status: String,
    val reconnected: Boolean,
    @SerializedName("server_now") val serverNow: String
)

data class WSPlayerJoinedPayload(
    @SerializedName("player_id") val playerId: String,
    @SerializedName("player_count") val playerCount: Int
)

data class WSPlayerDisconnectedPayload(
    @SerializedName("player_id") val playerId: String,
    @SerializedName("round_advanced") val roundAdvanced: Boolean,
    @SerializedName("game_ended") val gameEnded: Boolean,
    @SerializedName("current_round_number") val currentRoundNumber: Int
)

data class WSQuestionPayload(
    val content: String,
    val type: String // "text" | "image" | "audio"
)

data class WSAnswerPayload(
    val id: String,
    val content: String,
    val type: String // "text" | "image" | "audio"
)

data class WSRoundPayload(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("current_round_number") val currentRoundNumber: Int,
    @SerializedName("total_rounds") val totalRounds: Int,
    val question: WSQuestionPayload,
    val answers: List<WSAnswerPayload>,
    @SerializedName("round_ends_at") val roundEndsAt: String,
    @SerializedName("session_ends_at") val sessionEndsAt: String,
    @SerializedName("server_now") val serverNow: String
)

data class WSAnswerResultPayload(
    @SerializedName("session_id") val sessionId: String,
    val correct: Boolean,
    @SerializedName("points_awarded") val pointsAwarded: Int,
    @SerializedName("total_score") val totalScore: Int,
    @SerializedName("round_advanced") val roundAdvanced: Boolean,
    @SerializedName("game_ended") val gameEnded: Boolean,
    @SerializedName("current_round_number") val currentRoundNumber: Int
)

data class WSStateSyncPayload(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("player_id") val playerId: String,
    val status: String,
    @SerializedName("current_round_number") val currentRoundNumber: Int,
    @SerializedName("total_rounds") val totalRounds: Int,
    val question: WSQuestionPayload?,
    val answers: List<WSAnswerPayload>?,
    @SerializedName("already_answered") val alreadyAnswered: Boolean,
    @SerializedName("total_score") val totalScore: Int,
    @SerializedName("round_ends_at") val roundEndsAt: String?,
    @SerializedName("session_ends_at") val sessionEndsAt: String?,
    @SerializedName("server_now") val serverNow: String
)

data class WSLeaderboardPlayer(
    @SerializedName("player_id") val playerId: String,
    val score: Int,
    val name: String? = null,
    @SerializedName("player_name") val playerName: String? = null,
    val username: String? = null
)
data class WSGameEndedPayload(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("game_duration_ms") val gameDurationMs: Long,
    val leaderboard: List<WSLeaderboardPlayer>
)

sealed class GameSocketEvent {
    data object Connecting : GameSocketEvent()
    data class Connected(val payload: WSConnectedPayload) : GameSocketEvent()
    data class PlayerJoined(val payload: WSPlayerJoinedPayload) : GameSocketEvent()
    data class PlayerDisconnected(val payload: WSPlayerDisconnectedPayload) : GameSocketEvent()
    data class RoundStarted(val payload: WSRoundPayload, val isGameStart: Boolean) : GameSocketEvent()
    data class AnswerResult(val payload: WSAnswerResultPayload) : GameSocketEvent()
    data class StateSync(val payload: WSStateSyncPayload) : GameSocketEvent()
    data class GameEnded(val payload: WSGameEndedPayload) : GameSocketEvent()
    data class Error(val message: String, val code: String? = null) : GameSocketEvent()
    data object Disconnected : GameSocketEvent()
}