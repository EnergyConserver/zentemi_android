package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.core.LoadingStateManager
import com.example.padifeni_android.data.game.GameCatalogEntry
import com.example.padifeni_android.data.game.GameDisplayMediaType
import com.example.padifeni_android.data.game.GameMultimodalRoundMapper
import com.example.padifeni_android.data.local.LocalAudioPlayer
import com.example.padifeni_android.data.local.LocalMediaRepository
import com.example.padifeni_android.data.remote.SupabaseClientInstance
import com.example.padifeni_android.data.remote.ZentemiApiService
import com.example.padifeni_android.data.remote.game.GameSocketEvent
import com.example.padifeni_android.data.remote.game.GameWebSocketClient
import com.example.padifeni_android.data.remote.game.WSAnswerPayload
import com.example.padifeni_android.data.remote.game.WSAnswerResultPayload
import com.example.padifeni_android.data.remote.game.WSGameEndedPayload
import com.example.padifeni_android.data.remote.game.WSQuestionPayload
import com.example.padifeni_android.data.remote.game.WSRoundPayload
import com.example.padifeni_android.data.remote.game.WSStateSyncPayload
import com.example.padifeni_android.data.repository.AprendeRepositoryImpl
import com.example.padifeni_android.data.repository.PartidaRepositoryImpl
import com.example.padifeni_android.data.repository.TiendaRepositoryImpl
import com.example.padifeni_android.domain.model.CartaOpcion
import com.example.padifeni_android.domain.model.CriteriosPartida
import com.example.padifeni_android.domain.model.EstadoFlujoJuego
import com.example.padifeni_android.domain.model.ModalidadContenido
import com.example.padifeni_android.domain.model.OpcionesCreacionPartida
import com.example.padifeni_android.domain.model.PartidaState
import com.example.padifeni_android.domain.model.PreguntaActual
import com.example.padifeni_android.domain.model.RankingPlayer
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant

/**
 * ViewModel compartido dentro del subgrafo de navegación `juega_flow` que orquesta
 * todo el ciclo multijugador: configuración de partida, sala de espera, conexión WebSocket,
 * mapeo multimodal de rondas, temporizador sincronizado, audio y clasificación final.
 */
class JuegaSessionViewModel(
    private val repository: PartidaRepositoryImpl,
    private val apiService: ZentemiApiService,
    private val mediaRepository: LocalMediaRepository,
    private val audioPlayer: LocalAudioPlayer,
    private val tiendaRepository: TiendaRepositoryImpl,
    private val aprendeRepository: AprendeRepositoryImpl,
    private val socketClient: GameWebSocketClient = GameWebSocketClient()
) : ViewModel() {

    private val _criterios = mutableStateOf(CriteriosPartida())
    val criterios: State<CriteriosPartida> = _criterios

    private val _opcionesBackend = mutableStateOf(OpcionesCreacionPartida())
    val opcionesBackend: State<OpcionesCreacionPartida> = _opcionesBackend

    private val _errorSecciones = mutableStateOf(false)
    val errorSecciones: State<Boolean> = _errorSecciones

    private val _state = mutableStateOf(PartidaState())
    val state: State<PartidaState> = _state

    private var currentUserId: String = ""
    private var currentUserName: String = "Tú"
    private var timerJob: Job? = null
    private var pendingTransitionJob: Job? = null
    private var feedbackHoldUntilMs: Long = 0L
    private var roundMapper: GameMultimodalRoundMapper? = null

    private companion object {
        const val FEEDBACK_DISPLAY_DELAY_MS = 1_000L
    }

    private fun nowMonotonicMs(): Long = System.nanoTime() / 1_000_000L

    private fun remainingFeedbackDelayMs(): Long =
        (feedbackHoldUntilMs - nowMonotonicMs()).coerceAtLeast(0L)

    init {
        cargarOpcionesIniciales()
        observarAudio()
        observarEventosSocket()
        cargarIdentidadUsuario()
        cargarTarjetaEquipada()
        viewModelScope.launch { ensureCatalogLoaded() }
    }

    private suspend fun ensureCatalogLoaded(): GameMultimodalRoundMapper {
        roundMapper?.let { return it }
        return try {
            val items = aprendeRepository.getAprendeItems(forceRefresh = false)
            val entries = items.map { item ->
                GameCatalogEntry(
                    id = item.id,
                    spanish = item.subtitle,
                    yuhmu = item.title,
                    contentSection = item.contentSection
                )
            }
            GameMultimodalRoundMapper(entries, mediaRepository).also { roundMapper = it }
        } catch (_: Exception) {
            roundMapper ?: GameMultimodalRoundMapper(emptyList(), mediaRepository).also { roundMapper = it }
        }
    }

    /** Actualiza el diseño de carta equipado desde [TiendaRepositoryImpl] para renderizar las opciones. */
    fun cargarTarjetaEquipada(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            val resId = tiendaRepository.getEquippedCardDrawableRes(forceRefresh)
            _state.value = _state.value.copy(equippedCardRes = resId)
        }
    }

    private fun cargarOpcionesIniciales() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMensaje = null)
            try {
                LoadingStateManager.perform {
                    val opciones = repository.getOpcionesCreacionPartida()
                    _opcionesBackend.value = opciones
                    if (opciones.dificultades.isNotEmpty() && _criterios.value.dificultad.isBlank()) {
                        _criterios.value = _criterios.value.copy(dificultad = opciones.dificultades.first())
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    errorMensaje = e.message ?: "No se pudieron cargar las opciones de partida."
                )
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun cargarIdentidadUsuario() {
        viewModelScope.launch {
            val authUser = SupabaseClientInstance.client.auth.currentSessionOrNull()?.user
            currentUserId = authUser?.id.orEmpty()
            try {
                val account = apiService.getAccount()
                if (account.id.isNotBlank()) {
                    currentUserId = account.id
                }
                if (!account.name.isNullOrBlank()) {
                    currentUserName = account.name
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun observarAudio() {
        viewModelScope.launch {
            audioPlayer.playingKey.collect { key ->
                _state.value = _state.value.copy(audioReproduciendoseId = key)
            }
        }
    }

    private fun observarEventosSocket() {
        viewModelScope.launch {
            socketClient.events.collect { event ->
                when (event) {
                    is GameSocketEvent.Connecting -> {
                        _state.value = _state.value.copy(estadoConexion = "Conectando...", errorMensaje = null)
                    }
                    is GameSocketEvent.Connected -> {
                        val payload = event.payload
                        val nextFlujo = when (payload.status) {
                            "in_progress" -> EstadoFlujoJuego.EN_CURSO
                            "finished" -> EstadoFlujoJuego.TERMINADA
                            else -> EstadoFlujoJuego.SALA_ESPERA
                        }
                        _state.value = _state.value.copy(
                            sessionId = payload.sessionId,
                            joinCode = payload.joinCode,
                            estadoConexion = "connected",
                            jugadoresConectados = maxOf(_state.value.jugadoresConectados, 1),
                            flujo = nextFlujo
                        )
                    }
                    is GameSocketEvent.PlayerJoined -> {
                        _state.value = _state.value.copy(
                            jugadoresConectados = event.payload.playerCount
                        )
                    }
                    is GameSocketEvent.PlayerDisconnected -> {
                        val nuevoConteo = maxOf(1, _state.value.jugadoresConectados - 1)
                        _state.value = _state.value.copy(jugadoresConectados = nuevoConteo)
                    }
                    is GameSocketEvent.RoundStarted -> {
                        aplicarRonda(event.payload)
                    }
                    is GameSocketEvent.AnswerResult -> {
                        aplicarResultadoRespuesta(event.payload)
                    }
                    is GameSocketEvent.StateSync -> {
                        aplicarStateSync(event.payload)
                    }
                    is GameSocketEvent.GameEnded -> {
                        aplicarFinPartida(event.payload)
                    }
                    is GameSocketEvent.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            errorMensaje = event.message
                        )
                    }
                    is GameSocketEvent.Disconnected -> {
                        if (_state.value.flujo != EstadoFlujoJuego.TERMINADA) {
                            _state.value = _state.value.copy(estadoConexion = "Desconectado")
                        }
                    }
                }
            }
        }
    }

    /** Selecciona el nivel de [dificultad] para la creación de una nueva partida. */
    fun actualizarDificultad(dificultad: String) {
        _criterios.value = _criterios.value.copy(dificultad = dificultad)
    }

    /** Alterna la selección de [categoria]; `"Todas"` es mutuamente excluyente con categorías individuales. */
    fun toggleCategoria(categoria: String) {
        val actual = _criterios.value.categoriasSeleccionadas.toMutableList()
        if (categoria.equals("Todas", ignoreCase = true)) {
            if (actual.any { it.equals("Todas", ignoreCase = true) }) {
                actual.clear()
            } else {
                actual.clear()
                actual.add("Todas")
            }
        } else {
            actual.removeAll { it.equals("Todas", ignoreCase = true) }
            if (actual.contains(categoria)) {
                actual.remove(categoria)
            } else {
                actual.add(categoria)
            }
        }

        _criterios.value = _criterios.value.copy(categoriasSeleccionadas = actual)
        if (actual.isNotEmpty()) {
            _errorSecciones.value = false
        }
    }

    /**
     * Valida que haya al menos una sección seleccionada, crea la sesión vía REST,
     * conecta el WebSocket como anfitrión y ejecuta [onSuccess] para ir a la sala de espera.
     */
    fun crearPartida(onSuccess: () -> Unit) {
        if (_criterios.value.categoriasSeleccionadas.isEmpty()) {
            _errorSecciones.value = true
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMensaje = null)
            try {
                val (created, hostId) = LoadingStateManager.perform("Creando partida...") {
                    ensureCatalogLoaded()
                    cargarTarjetaEquipada()
                    if (currentUserId.isBlank()) {
                        cargarIdentidadUsuario()
                    }
                    val resolvedHostId = currentUserId.ifBlank {
                        SupabaseClientInstance.client.auth.currentSessionOrNull()?.user?.id.orEmpty()
                    }
                    val sessionCreated = repository.crearPartida(hostId = resolvedHostId, criterios = _criterios.value)
                    sessionCreated to resolvedHostId
                }

                _state.value = _state.value.copy(
                    sessionId = created.sessionId,
                    joinCode = created.joinCode.uppercase(),
                    esHost = true,
                    jugadoresConectados = 1,
                    flujo = EstadoFlujoJuego.SALA_ESPERA,
                    isLoading = false
                )

                socketClient.connect(joinCode = created.joinCode.uppercase(), playerId = hostId)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMensaje = e.message ?: "No se pudo crear la partida."
                )
            }
        }
    }

    /**
     * Conecta el WebSocket como invitado usando el código PIN de 6 caracteres [pinLimpio]
     * y ejecuta [onSuccess] al iniciar la transición hacia la sala de espera.
     */
    fun unirseAPartida(pinLimpio: String, onSuccess: () -> Unit) {
        val codigo = pinLimpio.trim().uppercase()
        if (codigo.length != 6) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMensaje = null)
            try {
                val playerId = LoadingStateManager.perform("Uniéndose a la partida...") {
                    ensureCatalogLoaded()
                    cargarTarjetaEquipada()
                    if (currentUserId.isBlank()) {
                        cargarIdentidadUsuario()
                    }
                    currentUserId.ifBlank {
                        SupabaseClientInstance.client.auth.currentSessionOrNull()?.user?.id.orEmpty()
                    }
                }

                _state.value = _state.value.copy(
                    joinCode = codigo,
                    esHost = false,
                    jugadoresConectados = 1,
                    flujo = EstadoFlujoJuego.SALA_ESPERA,
                    isLoading = false
                )

                socketClient.connect(joinCode = codigo, playerId = playerId)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMensaje = e.message ?: "No se pudo unir a la partida."
                )
            }
        }
    }

    /** Envía la orden `start_game` por WebSocket si el usuario actual es el anfitrión. */
    fun iniciarPartida() {
        if (!_state.value.esHost) return
        val enviado = socketClient.sendStartGame()
        if (!enviado) {
            _state.value = _state.value.copy(errorMensaje = "No se pudo enviar la orden de iniciar partida.")
        }
    }

    /**
     * Bloquea nuevas selecciones en la ronda actual, detiene el audio y envía `submit_answer`
     * con [answerId]; si el envío falla por red, revierte el bloqueo local.
     */
    fun seleccionarYEnviarRespuesta(answerId: String) {
        val actual = _state.value
        if (actual.yaRespondioRonda || actual.flujo != EstadoFlujoJuego.EN_CURSO) return

        audioPlayer.stop()
        _state.value = actual.copy(
            cartaSeleccionadaId = answerId,
            yaRespondioRonda = true,
            errorMensaje = null
        )

        val enviado = socketClient.sendSubmitAnswer(answerId)
        if (!enviado) {
            _state.value = _state.value.copy(
                yaRespondioRonda = false,
                cartaSeleccionadaId = null,
                errorMensaje = "No se pudo enviar la respuesta. Revisa tu conexión."
            )
        }
    }

    /** Alterna la reproducción/detención del audio cuando la pregunta actual es de modalidad `AUDIO`. */
    fun toggleAudioPregunta() {
        val pregunta = _state.value.pregunta ?: return
        if (pregunta.modalidad != ModalidadContenido.AUDIO) return
        if (pregunta.audioRes != null) {
            audioPlayer.toggleByResId("question", pregunta.audioRes)
        } else {
            audioPlayer.toggleByUuid("question", pregunta.content)
        }
    }

    private fun reproducirAudioPreguntaSiAplica(pregunta: PreguntaActual?) {
        if (pregunta != null && pregunta.modalidad == ModalidadContenido.AUDIO) {
            if (pregunta.audioRes != null) {
                audioPlayer.playResId("question", pregunta.audioRes)
            } else {
                audioPlayer.playUuid("question", pregunta.content)
            }
        }
    }

    private fun aplicarRonda(round: WSRoundPayload) {
        pendingTransitionJob?.cancel()
        audioPlayer.stop()
        val waitMs = remainingFeedbackDelayMs()
        if (waitMs > 0L) {
            timerJob?.cancel()
        }
        val receivedAtMs = nowMonotonicMs()
        val segundosIniciales = calcularSegundosRestantes(round.serverNow, round.roundEndsAt)

        pendingTransitionJob = viewModelScope.launch {
            val mapper = ensureCatalogLoaded()
            val mapped = mapper.mapRound(
                sessionId = round.sessionId,
                roundNumber = round.currentRoundNumber,
                questionContent = round.question.content,
                questionBackendType = round.question.type,
                answers = round.answers.map { Triple(it.id, it.content, it.type) }
            )

            val preguntaMapped = toPreguntaActual(mapped.question)
            val cartasMapped = mapped.answers.map { toCartaOpcion(it) }

            val pendingWaitMs = (waitMs - (nowMonotonicMs() - receivedAtMs)).coerceAtLeast(0L)
            if (pendingWaitMs > 0L) {
                delay(pendingWaitMs)
            }

            val elapsedSeconds = ((nowMonotonicMs() - receivedAtMs) / 1000L).toInt()
            val segundosAjustados = (segundosIniciales - elapsedSeconds).coerceAtLeast(0)

            _state.value = _state.value.copy(
                sessionId = round.sessionId,
                flujo = EstadoFlujoJuego.EN_CURSO,
                rondaActual = round.currentRoundNumber,
                totalRondas = round.totalRounds,
                segundosRestantes = segundosAjustados,
                pregunta = preguntaMapped,
                opcionesCartas = cartasMapped,
                cartaSeleccionadaId = null,
                yaRespondioRonda = false,
                ultimaRespuestaCorrecta = null,
                puntosGanadosRonda = 0,
                errorMensaje = null
            )

            reproducirAudioPreguntaSiAplica(preguntaMapped)
            iniciarTemporizador(segundosAjustados)
        }
    }

    private fun aplicarStateSync(sync: WSStateSyncPayload) {
        pendingTransitionJob?.cancel()
        feedbackHoldUntilMs = 0L
        audioPlayer.stop()
        val flujo = when (sync.status) {
            "in_progress" -> EstadoFlujoJuego.EN_CURSO
            "finished" -> EstadoFlujoJuego.TERMINADA
            else -> EstadoFlujoJuego.SALA_ESPERA
        }

        val segundos = if (sync.roundEndsAt != null) {
            calcularSegundosRestantes(sync.serverNow, sync.roundEndsAt)
        } else {
            0
        }

        viewModelScope.launch {
            val mapper = ensureCatalogLoaded()
            val q = sync.question
            val ans = sync.answers.orEmpty()

            val (preguntaMapped, cartasMapped) = if (q != null) {
                val mapped = mapper.mapRound(
                    sessionId = sync.sessionId,
                    roundNumber = sync.currentRoundNumber,
                    questionContent = q.content,
                    questionBackendType = q.type,
                    answers = ans.map { Triple(it.id, it.content, it.type) }
                )
                toPreguntaActual(mapped.question) to mapped.answers.map { toCartaOpcion(it) }
            } else {
                null to emptyList()
            }

            _state.value = _state.value.copy(
                sessionId = sync.sessionId,
                flujo = flujo,
                rondaActual = sync.currentRoundNumber,
                totalRondas = sync.totalRounds,
                segundosRestantes = segundos,
                tusPuntos = sync.totalScore,
                pregunta = preguntaMapped,
                opcionesCartas = cartasMapped,
                cartaSeleccionadaId = null,
                yaRespondioRonda = sync.alreadyAnswered,
                ultimaRespuestaCorrecta = null,
                puntosGanadosRonda = 0
            )

            if (flujo == EstadoFlujoJuego.EN_CURSO) {
                reproducirAudioPreguntaSiAplica(preguntaMapped)
                if (segundos > 0) {
                    iniciarTemporizador(segundos)
                }
            }
        }
    }

    private fun aplicarResultadoRespuesta(result: WSAnswerResultPayload) {
        feedbackHoldUntilMs = nowMonotonicMs() + FEEDBACK_DISPLAY_DELAY_MS
        if (result.roundAdvanced || result.gameEnded) {
            timerJob?.cancel()
        }
        _state.value = _state.value.copy(
            tusPuntos = result.totalScore,
            ultimaRespuestaCorrecta = result.correct,
            puntosGanadosRonda = result.pointsAwarded
        )
    }

    private fun aplicarFinPartida(ended: WSGameEndedPayload) {
        pendingTransitionJob?.cancel()
        timerJob?.cancel()
        audioPlayer.stop()
        val waitMs = remainingFeedbackDelayMs()

        pendingTransitionJob = viewModelScope.launch {
            if (waitMs > 0L) {
                delay(waitMs)
            }

            val ranking = ended.leaderboard
                .sortedByDescending { it.score }
                .mapIndexed { index, entry ->
                    val esMio = currentUserId.isNotBlank() &&
                            entry.playerId.equals(currentUserId, ignoreCase = true)
                    RankingPlayer(
                        puesto = index + 1,
                        playerId = entry.playerId,
                        nombre = if (esMio) currentUserName else "Jugador ${index + 1}",
                        puntos = entry.score,
                        esUsuario = esMio
                    )
                }

            val puntuacionUsuario = ranking.firstOrNull { it.esUsuario }?.puntos ?: _state.value.tusPuntos

            _state.value = _state.value.copy(
                flujo = EstadoFlujoJuego.TERMINADA,
                tusPuntos = puntuacionUsuario,
                rankingFinal = ranking
            )
        }
    }

    private fun toPreguntaActual(
        mapped: com.example.padifeni_android.data.game.MappedRoundQuestion
    ): PreguntaActual {
        return when (mapped.displayType) {
            GameDisplayMediaType.IMAGE -> PreguntaActual(
                content = mapped.content,
                modalidad = ModalidadContenido.IMAGE,
                imageRes = mediaRepository.imageId(mapped.content)
            )
            GameDisplayMediaType.AUDIO -> PreguntaActual(
                content = mapped.content,
                modalidad = ModalidadContenido.AUDIO,
                audioRes = mediaRepository.audioId(mapped.content)
            )
            GameDisplayMediaType.TEXT -> PreguntaActual(
                content = mapped.content,
                modalidad = ModalidadContenido.TEXT
            )
        }
    }

    private fun toCartaOpcion(
        mapped: com.example.padifeni_android.data.game.MappedRoundAnswer
    ): CartaOpcion {
        return when (mapped.displayType) {
            GameDisplayMediaType.IMAGE -> CartaOpcion(
                id = mapped.id,
                content = mapped.content,
                modalidad = ModalidadContenido.IMAGE,
                imageRes = mediaRepository.imageId(mapped.content)
            )
            GameDisplayMediaType.TEXT,
            GameDisplayMediaType.AUDIO -> CartaOpcion(
                id = mapped.id,
                content = mapped.content,
                modalidad = ModalidadContenido.TEXT
            )
        }
    }

    private fun calcularSegundosRestantes(serverNowIso: String, roundEndsAtIso: String): Int {
        return try {
            val now = Instant.parse(serverNowIso)
            val ends = Instant.parse(roundEndsAtIso)
            Duration.between(now, ends).seconds.toInt().coerceAtLeast(0)
        } catch (_: Exception) {
            0
        }
    }

    private fun iniciarTemporizador(segundosIniciales: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var restante = segundosIniciales
            while (restante > 0) {
                delay(1000L)
                restante = (restante - 1).coerceAtLeast(0)
                _state.value = _state.value.copy(segundosRestantes = restante)
            }
        }
    }

    /** Limpia el banner de error visible en las pantallas de juego. */
    fun limpiarError() {
        _state.value = _state.value.copy(errorMensaje = null)
    }

    /** Cancela temporizador y audio, cierra el WebSocket y restablece el estado conservando criterios y opciones. */
    fun salirDePartida() {
        pendingTransitionJob?.cancel()
        feedbackHoldUntilMs = 0L
        timerJob?.cancel()
        audioPlayer.stop()
        socketClient.disconnect()
        val criteriosActuales = _criterios.value
        val opcionesActuales = _opcionesBackend.value
        _state.value = PartidaState(flujo = EstadoFlujoJuego.CONFIGURACION)
        _criterios.value = criteriosActuales
        _opcionesBackend.value = opcionesActuales
    }

    override fun onCleared() {
        pendingTransitionJob?.cancel()
        timerJob?.cancel()
        audioPlayer.release()
        socketClient.disconnect()
        super.onCleared()
    }
}