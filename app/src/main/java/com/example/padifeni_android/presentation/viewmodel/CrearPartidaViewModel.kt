package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.CriteriosPartida
import com.example.padifeni_android.domain.model.OpcionesCreacionPartida
import com.example.padifeni_android.domain.repository.PartidaRepository
import kotlinx.coroutines.launch

class CrearPartidaViewModel(
    private val repository: PartidaRepository
) : ViewModel() {

    private val _criterios = mutableStateOf(CriteriosPartida())
    val criterios: State<CriteriosPartida> = _criterios

    private val _opcionesBackend = mutableStateOf(OpcionesCreacionPartida())
    val opcionesBackend: State<OpcionesCreacionPartida> = _opcionesBackend

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    // Estado para controlar el error si intenta avanzar sin seleccionar ninguna sección
    private val _errorSecciones = mutableStateOf(false)
    val errorSecciones: State<Boolean> = _errorSecciones

    init {
        cargarOpcionesDesdeBackend()
    }

    private fun cargarOpcionesDesdeBackend() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val opciones = repository.getOpcionesCreacionPartida()
                _opcionesBackend.value = opciones

                // Seleccionar una dificultad por defecto si está vacía
                if (opciones.dificultades.isNotEmpty() && _criterios.value.dificultad.isBlank()) {
                    _criterios.value = _criterios.value.copy(dificultad = opciones.dificultades.first())
                }
            } catch (e: Exception) {
                // Manejo de error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun actualizarDificultad(dificultad: String) {
        _criterios.value = _criterios.value.copy(dificultad = dificultad)
    }

    // Método para agregar o quitar secciones de forma múltiple
    fun toggleCategoria(categoria: String) {
        val listaActual = _criterios.value.categoriasSeleccionadas.toMutableList()
        if (listaActual.contains(categoria)) {
            listaActual.remove(categoria)
        } else {
            listaActual.add(categoria)
        }

        _criterios.value = _criterios.value.copy(categoriasSeleccionadas = listaActual)

        // Limpiamos el error en cuanto seleccione al menos una
        if (listaActual.isNotEmpty()) {
            _errorSecciones.value = false
        }
    }

    fun crearPartidaEnBackend(onSuccess: (String) -> Unit) {
        // Regla: Debe seleccionar al menos 1 sección
        if (_criterios.value.categoriasSeleccionadas.isEmpty()) {
            _errorSecciones.value = true
            return
        }

        viewModelScope.launch {
            val configuracionActual = _criterios.value

            // TODO: Aquí puedes pasar 'configuracionActual' a tu repositorio para que el backend
            // genere las tarjetas y el vocabulario en base a estas secciones y dificultad.
            // val pinGenerado = repository.crearPartidaConFiltros(configuracionActual)

            // Simulamos la respuesta exitosa devolviendo un PIN de sala
            val pinGenerado = "SALA-XYZ"
            onSuccess(pinGenerado)
        }
    }
}