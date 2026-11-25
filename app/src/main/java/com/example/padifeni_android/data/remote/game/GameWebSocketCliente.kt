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

class GameWebSocketClient(
    private val gson: Gson = Gson()
) {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val _events = MutableSharedFlow<GameSocketEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<GameSocketEvent> = _events.asSharedFlow()

    private var webSocket: WebSocket? = null
    private var intentionalClose = false

    private suspend fun resolveBearerToken(): String? {
        val currentToken = SessionManager.getToken()
        if (!currentToken.isNullOrBlank()) return currentToken
        return SupabaseClientInstance.client.auth.currentSessionOrNull()?.accessToken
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
                    val detail = response?.message?.takeIf { it.isNotBlank() }
                    _events.tryEmit(
                        GameSocketEvent.Error(
                            t.message ?: detail ?: "Error de conexión en tiempo real."
                        )
                    )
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

    fun sendStartGame(): Boolean {
        val msg = WSClientMessage(
            type = "start_game",
            requestId = "req-start-${UUID.randomUUID()}"
        )
        return sendJson(msg)
    }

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