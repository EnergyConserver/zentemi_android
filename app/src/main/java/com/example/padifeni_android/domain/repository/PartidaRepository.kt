package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.PartidaState

interface PartidaRepository {
    suspend fun getPartidaData(): PartidaState
    suspend fun enviarRespuesta(cartaId: Int): Pair<Boolean, PartidaState>
}