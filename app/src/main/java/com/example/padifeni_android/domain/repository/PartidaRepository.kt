package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.CriteriosPartida
import com.example.padifeni_android.domain.model.OpcionesCreacionPartida
import com.example.padifeni_android.domain.model.PartidaState

interface PartidaRepository {
    suspend fun getPartidaData(criterios: CriteriosPartida? = null): PartidaState
    suspend fun enviarRespuesta(cartaId: Int): Pair<Boolean, PartidaState>
    suspend fun getOpcionesCreacionPartida(): OpcionesCreacionPartida
}