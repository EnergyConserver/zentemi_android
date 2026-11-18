package com.example.padifeni_android.data.repository

import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.CartaOpcion
import com.example.padifeni_android.domain.model.CriteriosPartida
import com.example.padifeni_android.domain.model.OpcionesCreacionPartida
import com.example.padifeni_android.domain.model.PartidaState
import com.example.padifeni_android.domain.model.RankingPlayer
import com.example.padifeni_android.domain.repository.PartidaRepository

class PartidaRepositoryImpl : PartidaRepository {
    private var puntosActuales = 100

    private val rankingInicial = listOf(
        RankingPlayer(1, "Jugador Backend 1", 230),
        RankingPlayer(2, "Jugador Backend 2", 189)
    )

    private val barajaCartas = listOf(
        CartaOpcion(1, "Vocabulario 1", R.drawable.ic_logo_w, esCorrecta = false),
        CartaOpcion(2, "Vocabulario Correcto", esCorrecta = true),
        CartaOpcion(3, "Vocabulario 3", esCorrecta = false),
        CartaOpcion(4, "Vocabulario 4", esCorrecta = false),
        CartaOpcion(5, "Vocabulario 5", esCorrecta = false)
    )

    override suspend fun getOpcionesCreacionPartida(): OpcionesCreacionPartida {
        return OpcionesCreacionPartida(
            dificultades = listOf("Fácil", "Medio", "Difícil", "Extremo"),
            categorias = listOf(
                "Números", "Cuerpo", "Familia", "Frutas y plantas",
                "Alimentos", "Animales", "Ropa y accesorios",
                "Objetos", "Saludos", "Verbos", "Colores y adjetivos",
                "Clima", "Artículos"
            )
        )
    }

    override suspend fun getPartidaData(criterios: CriteriosPartida?): PartidaState {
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

        // Generamos nuevas opciones aleatorias para que las cartas se refresquen en la mesa
        val nuevasOpciones = barajaCartas.shuffled().take(3)

        // Actualizamos los puntos del usuario dentro del ranking simulado
        val rankingActualizado = rankingInicial.map { player ->
            if (player.esUsuario) player.copy(puntos = puntosActuales) else player
        }

        val newState = PartidaState(
            tiempoRestante = "20:05",
            tusPuntos = puntosActuales,
            ranking = rankingActualizado,
            opcionesCartas = nuevasOpciones // Mantenemos las nuevas cartas para que no desaparezcan
        )

        return Pair(esAcierto, newState)
    }
}