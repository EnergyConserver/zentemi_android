package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.CriteriosPartida
import com.example.padifeni_android.domain.model.OpcionesCreacionPartida
import com.example.padifeni_android.domain.model.PartidaState

/**
 * Contrato del repositorio encargado de proveer opciones y soporte de partidas.
 */
interface PartidaRepository {
    /** Obtiene un estado inicial o de respaldo para una partida. */
    suspend fun getPartidaData(criterios: CriteriosPartida? = null): PartidaState
    /** Envía una respuesta en implementaciones basadas en repositorio REST. */
    suspend fun enviarRespuesta(cartaId: Int): Pair<Boolean, PartidaState>
    /** Devuelve las dificultades y categorías disponibles para configurar una partida. */
    suspend fun getOpcionesCreacionPartida(): OpcionesCreacionPartida
}