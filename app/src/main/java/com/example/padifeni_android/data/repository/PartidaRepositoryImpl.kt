package com.example.padifeni_android.data.repository

import com.example.padifeni_android.data.remote.CreateGameSessionRequest
import com.example.padifeni_android.data.remote.CreateGameSessionResponse
import com.example.padifeni_android.data.remote.ZentemiApiService
import com.example.padifeni_android.domain.model.CriteriosPartida
import com.example.padifeni_android.domain.model.GameDifficulty
import com.example.padifeni_android.domain.model.GameSection
import com.example.padifeni_android.domain.model.OpcionesCreacionPartida
import com.example.padifeni_android.domain.model.PartidaState
import com.example.padifeni_android.domain.repository.PartidaRepository

/**
 * Implementación de [PartidaRepository] encargada de proveer las opciones de configuración
 * y crear sesiones multijugador en el backend mediante `POST v1/gamesession/`.
 */
class PartidaRepositoryImpl(
    private val apiService: ZentemiApiService
) : PartidaRepository {

    /** Retorna las dificultades y secciones disponibles definidas en [GameDifficulty] y [GameSection]. */
    override suspend fun getOpcionesCreacionPartida(): OpcionesCreacionPartida {
        return OpcionesCreacionPartida(
            dificultades = GameDifficulty.entries.map { it.labelEs },
            categorias = GameSection.availableUiLabels()
        )
    }

    override suspend fun getPartidaData(criterios: CriteriosPartida?): PartidaState {
        return PartidaState()
    }

    override suspend fun enviarRespuesta(cartaId: Int): Pair<Boolean, PartidaState> {
        return Pair(false, PartidaState())
    }

    /**
     * Crea una nueva partida en el backend convirtiendo las etiquetas UI de [criterios]
     * a sus slugs correspondientes para el usuario anfitrión [hostId].
     */
    suspend fun crearPartida(
        hostId: String,
        criterios: CriteriosPartida
    ): CreateGameSessionResponse {
        val dificultadSlug = GameDifficulty.fromLabel(criterios.dificultad).backendSlug
        val seccionesSlug = GameSection.toBackendSlugs(criterios.categoriasSeleccionadas)

        return apiService.createGameSession(
            CreateGameSessionRequest(
                hostId = hostId,
                difficulty = dificultadSlug,
                selectedSections = seccionesSlug
            )
        )
    }
}