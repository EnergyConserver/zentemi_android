package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.PartidaState
import com.example.padifeni_android.domain.usecase.GetPartidaDataUseCase
import kotlinx.coroutines.launch

class PartidaViewModel(
    private val useCase: GetPartidaDataUseCase
) : ViewModel() {

    private val _state = mutableStateOf(PartidaState())
    val state: State<PartidaState> = _state

    private val _feedbackMensaje = mutableStateOf<String?>(null)
    val feedbackMensaje: State<String?> = _feedbackMensaje

    init {
        cargarPartida()
    }

    fun cargarPartida() {
        viewModelScope.launch {
            _state.value = useCase.getPartida()
        }
    }

    fun seleccionarCarta(cartaId: Int) {
        viewModelScope.launch {
            val (acierto, nuevoEstado) = useCase.responder(cartaId)
            _state.value = nuevoEstado
            _feedbackMensaje.value = if (acierto) "¡Correcto! +30 pts" else "¡Incorrecto!"
        }
    }

    fun reproducirAudio() {
        // Lógica para disparar la reproducción del audio recibido por el servidor
    }
}