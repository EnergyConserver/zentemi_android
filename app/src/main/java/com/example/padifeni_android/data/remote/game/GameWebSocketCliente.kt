package com.example.padifeni_android.data.remote.game

import com.example.padifeni_android.data.remote.RetrofitClient
import com.example.padifeni_android.data.remote.SessionManager
import com.example.padifeni_android.data.remote.SupabaseClientInstance
import com.google.gson.Gson
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Cliente WebSocket basado en OkHttp para partidas multijugador en tiempo real sobre
 * `wss://api.padifeni.app/v1/gamesession/ws`.
 * Gestiona autenticación Bearer desde Supabase, keep-alive cada 20 s y emisión de [events].
 *
 * @property gson Instancia de Gson para serializar y deserializar sobres JSON.
 */
class GameWebSocketClient(
    private val gson: Gson = Gson()
) {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val _events = MutableSharedFlow<GameSocketEvent>(extraBufferCapacity = 64)
    /** Flujo caliente de eventos provenientes de la conexión WebSocket. */
    val events: SharedFlow<GameSocketEvent> = _events.asSharedFlow()

    private var webSocket: WebSocket? = null
    private var intentionalClose = false

    private suspend fun resolveBearerToken(): String? {
        val freshToken = runCatching {
            val auth = SupabaseClientInstance.client.auth
            if (auth.currentSessionOrNull() == null) {
                auth.loadFromStorage()
            }
            if (auth.currentSessionOrNull() != null) {
                runCatching { auth.refreshCurrentSession() }
            }
            auth.currentSessionOrNull()?.accessToken
        }.getOrNull()

        if (!freshToken.isNullOrBlank()) {
            SessionManager.setToken(freshToken)
            return freshToken
        }
        return SessionManager.getToken()
    }

    private fun buildSocketUrl(joinCode: String, playerId: String): String {
        val baseUrl = RetrofitClient.BASE_URL.trimEnd('/')
        val wsBase = when {
            baseUrl.startsWith("https://") -> "wss://" + baseUrl.removePrefix("https://")
            baseUrl.startsWith("http://") -> "ws://" + baseUrl.removePrefix("http://")
            else -> baseUrl
        }
        return "$wsBase/v1/gamesession/ws?join_code=$joinCode&player_id=$playerId"
    }

    private fun mapFailureMessage(t: Throwable, response: Response?): String {
        val code = response?.code
        if (code != null) {
            return when (code) {
                400 -> "Solicitud inválida al conectarse a la sala (400)."
                401 -> "Tu sesión expiró o no es válida (401). Inicia sesión nuevamente."
                403 -> "No tienes permiso para acceder a esta partida (403)."
                404 -> "No se encontró ninguna partida con ese código PIN (404)."
                in 500..599 -> "El servidor de juego no está disponible en este momento ($code)."
                else -> response.message.takeIf { it.isNotBlank() }
                    ?: "Error de conexión ($code)."
            }
        }
        return t.message?.takeIf { it.isNotBlank() } ?: "Error de conexión en tiempo real."
    }

    /**
     * Abre la conexión WebSocket autenticada para la sala [joinCode] y el jugador [playerId].
     * Cierra cualquier conexión previa antes de reconectar.
     */
    suspend fun connect(joinCode: String, playerId: String) {
        disconnect()
        intentionalClose = false
        _events.tryEmit(GameSocketEvent.Connecting)

        val token = resolveBearerToken()
        if (token.isNullOrBlank()) {
            _events.tryEmit(GameSocketEvent.Error("No se encontró sesión activa para autenticar el WebSocket."))
            return
        }

        val url = buildSocketUrl(joinCode.uppercase(), playerId)
        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/json")
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                // El servidor enviará el evento "connected" con el payload inicial.
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleIncomingMessage(text)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (!intentionalClose) {
                    _events.tryEmit(GameSocketEvent.Error(mapFailureMessage(t, response)))
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _events.tryEmit(GameSocketEvent.Disconnected)
            }
        })
    }

    private fun handleIncomingMessage(rawJson: String) {
        try {
            val envelope = gson.fromJson(rawJson, WSServerEnvelope::class.java) ?: return
            val payloadElement = envelope.payload

            when (envelope.type) {
                "connected" -> {
                    payloadElement?.let {
                        val data = gson.fromJson(it, WSConnectedPayload::class.java)
                        _events.tryEmit(GameSocketEvent.Connected(data))
                    }
                }
                "player_joined" -> {
                    payloadElement?.let {
                        val data = gson.fromJson(it, WSPlayerJoinedPayload::class.java)
                        _events.tryEmit(GameSocketEvent.PlayerJoined(data))
                    }
                }
                "player_disconnected" -> {
                    payloadElement?.let {
                        val data = gson.fromJson(it, WSPlayerDisconnectedPayload::class.java)
                        _events.tryEmit(GameSocketEvent.PlayerDisconnected(data))
                    }
                }
                "game_started" -> {
                    payloadElement?.let {
                        val data = gson.fromJson(it, WSRoundPayload::class.java)
                        _events.tryEmit(GameSocketEvent.RoundStarted(data, isGameStart = true))
                    }
                }
                "round_started" -> {
                    payloadElement?.let {
                        val data = gson.fromJson(it, WSRoundPayload::class.java)
                        _events.tryEmit(GameSocketEvent.RoundStarted(data, isGameStart = false))
                    }
                }
                "answer_result" -> {
                    payloadElement?.let {
                        val data = gson.fromJson(it, WSAnswerResultPayload::class.java)
                        _events.tryEmit(GameSocketEvent.AnswerResult(data))
                    }
                }
                "state_sync" -> {
                    payloadElement?.let {
                        val data = gson.fromJson(it, WSStateSyncPayload::class.java)
                        _events.tryEmit(GameSocketEvent.StateSync(data))
                    }
                }
                "game_ended" -> {
                    payloadElement?.let {
                        val data = gson.fromJson(it, WSGameEndedPayload::class.java)
                        _events.tryEmit(GameSocketEvent.GameEnded(data))
                    }
                }
                "error" -> {
                    val errMsg = envelope.error?.message ?: "Error reportado por el servidor."
                    _events.tryEmit(GameSocketEvent.Error(errMsg, envelope.error?.code))
                }
            }
        } catch (e: Exception) {
            _events.tryEmit(GameSocketEvent.Error("No se pudo interpretar un mensaje del servidor: ${e.message}"))
        }
    }

    /** Envía la orden `start_game` (solo válida para el anfitrión en sala de espera). */
    fun sendStartGame(): Boolean {
        val msg = WSClientMessage(
            type = "start_game",
            requestId = "req-start-${UUID.randomUUID()}"
        )
        return sendJson(msg)
    }

    /** Envía la respuesta seleccionada (`submit_answer`) con el identificador [answerId]. */
    fun sendSubmitAnswer(answerId: String): Boolean {
        val msg = WSClientMessage(
            type = "submit_answer",
            requestId = "req-answer-${UUID.randomUUID()}",
            payload = WSSubmitAnswerPayload(answerId = answerId)
        )
        return sendJson(msg)
    }

    private fun sendJson(message: WSClientMessage): Boolean {
        val socket = webSocket ?: return false
        return try {
            socket.send(gson.toJson(message))
        } catch (_: Exception) {
            false
        }
    }

    /** Cierra limpiamente la sesión WebSocket activa marcando el cierre como intencional. */
    fun disconnect() {
        intentionalClose = true
        try {
            webSocket?.close(1000, "Client closed session")
        } catch (_: Exception) {
        } finally {
            webSocket = null
        }
    }
}