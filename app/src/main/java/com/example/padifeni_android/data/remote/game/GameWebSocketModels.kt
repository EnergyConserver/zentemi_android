package com.example.padifeni_android.data.remote.game

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/** Mensaje genérico enviado del cliente Android al servidor por WebSocket. */
data class WSClientMessage(
    val type: String,
    @SerializedName("request_id") val requestId: String? = null,
    val payload: Any? = null
)

/** Payload del mensaje `submit_answer` con el identificador de carta elegida. */
data class WSSubmitAnswerPayload(
    @SerializedName("answer_id") val answerId: String
)

/** Sobre estándar de mensajes entrantes enviados por el servidor de juego. */
data class WSServerEnvelope(
    val type: String,
    @SerializedName("request_id") val requestId: String? = null,
    val payload: JsonElement? = null,
    val error: WSErrorPayload? = null
)

/** Payload estructurado de error recibido dentro de un mensaje WebSocket. */
data class WSErrorPayload(
    val code: String,
    val message: String
)

/** Payload del evento `connected` con el estado inicial de la sala. */
data class WSConnectedPayload(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("player_id") val playerId: String,
    @SerializedName("join_code") val joinCode: String,
    val status: String,
    val reconnected: Boolean,
    @SerializedName("server_now") val serverNow: String
)

/** Payload del evento `player_joined` con el conteo actualizado de participantes. */
data class WSPlayerJoinedPayload(
    @SerializedName("player_id") val playerId: String,
    @SerializedName("player_count") val playerCount: Int
)

/** Payload del evento `player_disconnected` cuando otro jugador abandona la sala. */
data class WSPlayerDisconnectedPayload(
    @SerializedName("player_id") val playerId: String,
    @SerializedName("round_advanced") val roundAdvanced: Boolean,
    @SerializedName("game_ended") val gameEnded: Boolean,
    @SerializedName("current_round_number") val currentRoundNumber: Int
)

/** Pregunta enviada en una ronda (`type` puede ser `"text"`, `"image"` o `"audio"`). */
data class WSQuestionPayload(
    val content: String,
    val type: String // "text" | "image" | "audio"
)

/** Opción de respuesta recibida en una ronda. */
data class WSAnswerPayload(
    val id: String,
    val content: String,
    val type: String // "text" | "image" | "audio"
)

/** Payload de los eventos `game_started` y `round_started`. */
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

/** Payload del evento `answer_result` tras evaluar una respuesta enviada. */
data class WSAnswerResultPayload(
    @SerializedName("session_id") val sessionId: String,
    val correct: Boolean,
    @SerializedName("points_awarded") val pointsAwarded: Int,
    @SerializedName("total_score") val totalScore: Int,
    @SerializedName("round_advanced") val roundAdvanced: Boolean,
    @SerializedName("game_ended") val gameEnded: Boolean,
    @SerializedName("current_round_number") val currentRoundNumber: Int
)

/** Payload del evento `state_sync` para sincronizar el estado completo al reconectar. */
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

/** Registro de un jugador dentro del leaderboard final de `game_ended`. */
data class WSLeaderboardPlayer(
    @SerializedName("player_id") val playerId: String,
    val score: Int,
    val name: String? = null,
    @SerializedName("player_name") val playerName: String? = null,
    val username: String? = null
)

/** Payload del evento `game_ended` con duración total y ranking final. */
data class WSGameEndedPayload(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("game_duration_ms") val gameDurationMs: Long,
    val leaderboard: List<WSLeaderboardPlayer>
)

/**
 * Jerarquía sellada de eventos de ciclo de vida y mensajes WebSocket emitidos por [GameWebSocketClient].
 */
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