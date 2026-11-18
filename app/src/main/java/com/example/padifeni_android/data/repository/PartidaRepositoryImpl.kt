package com.example.padifeni_android.data.repository

import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.CartaOpcion
import com.example.padifeni_android.domain.model.PartidaState
import com.example.padifeni_android.domain.model.RankingPlayer
import com.example.padifeni_android.domain.repository.PartidaRepository

class PartidaRepositoryImpl : PartidaRepository {
    private var puntosActuales = 100

    private val rankingInicial = listOf(
        RankingPlayer(1, "Jhony", 230),
        RankingPlayer(2, "Lucho", 189),
        RankingPlayer(3, "kevin", 129)
    )

    private val barajaCartas = listOf(
        CartaOpcion(1, "", R.drawable.ic_logo_w, esCorrecta = false),
        CartaOpcion(2, "Hya", esCorrecta = true),
        CartaOpcion(3, "Mui", esCorrecta = false),
        CartaOpcion(4, "Yo", esCorrecta = false),
        CartaOpcion(5, "Fu", esCorrecta = false)
    )

    override suspend fun getPartidaData(): PartidaState {
        return PartidaState(
            tiempoRestante = "20:10",
            tusPuntos = puntosActuales,
            ranking = rankingInicial,
            opcionesCartas = barajaCartas.shuffled().take(3)
        )
    }

    override suspend fun enviarRespuesta(cartaId: Int): Pair<Boolean, PartidaState> {
        val seleccionada = barajaCartas.find { it.id == cartaId }
        val esAcierto = seleccionada?.esCorrecta == true

        if (esAcierto) {
            puntosActuales += 30
        }

        // Al acertar o fallar, se reemplazan/rotan todas las cartas en mesa como solicitaste
        val nuevasOpciones = barajaCartas.shuffled().take(3)

        val newState = PartidaState(
            tiempoRestante = "20:05",
            tusPuntos = puntosActuales,
            ranking = rankingInicial.map { if (it.esUsuario) it.copy(puntos = puntosActuales) else it },
            opcionesCartas = nuevasOpciones
        )

        return Pair(esAcierto, newState)
    }
}