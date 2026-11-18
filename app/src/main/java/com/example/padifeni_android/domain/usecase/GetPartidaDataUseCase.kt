package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.PartidaState
import com.example.padifeni_android.domain.repository.PartidaRepository

class GetPartidaDataUseCase(private val repository: PartidaRepository) {
    suspend fun getPartida(): PartidaState {
        return repository.getPartidaData()
    }

    suspend fun responder(cartaId: Int): Pair<Boolean, PartidaState> {
        return repository.enviarRespuesta(cartaId)
    }
}