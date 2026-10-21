package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.CriteriosPartida
import kotlinx.coroutines.launch

class CrearPartidaViewModel : ViewModel() {

    private val _criterios = mutableStateOf(CriteriosPartida())
    val criterios: State<CriteriosPartida> = _criterios

    fun actualizarPredeterminada(valor: Boolean) {
        _criterios.value = _criterios.value.copy(partidaPredeterminada = valor)
    }

    fun actualizarJugadores(max: Int) {
        _criterios.value = _criterios.value.copy(jugadoresMaximos = max)
    }

    fun actualizarCategoria(categoria: String) {
        _criterios.value = _criterios.value.copy(categoria = categoria)
    }

    fun actualizarDificultad(dificultad: String) {
        _criterios.value = _criterios.value.copy(dificultad = dificultad)
    }

    fun actualizarDuracionRonda(segundos: Int) {
        _criterios.value = _criterios.value.copy(duracionPorRonda = segundos)
    }

    val permitirPistas: (Boolean) -> Unit = { permitir ->
        _criterios.value = _criterios.value.copy(permitirPistas = permitir)
    }

    fun actualizarEsPrivada(privada: Boolean) {
        _criterios.value = _criterios.value.copy(esPrivada = privada)
    }

    fun actualizarCantidadRondas(rondas: Int) {
        _criterios.value = _criterios.value.copy(cantidadRondas = rondas)
    }

    // Método listo para consumir y enviar al backend cuando el usuario cree la sala/pin
    fun crearPartidaEnBackend(onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            val configuracionActual = _criterios.value

            // TODO: Aquí harás la llamada a tu repositorio/UseCase:
            // val resultado = repository.crearPartida(configuracionActual)

            // Simulamos la respuesta exitosa del backend devolviendo un PIN o ID de sala:
            val pinGenerado = "SALA-XYZ"
            onSuccess(pinGenerado)
        }
    }
}