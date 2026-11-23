package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.domain.usecase.GetTiendaDataUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TiendaViewModel(
    private val getTiendaDataUseCase: GetTiendaDataUseCase,
    private val onTiendaUpdated: () -> Unit = {}
) : ViewModel() {

    private val _puntos = mutableStateOf("0")
    val puntos: State<String> = _puntos

    private val _items = mutableStateOf<List<TiendaItem>>(emptyList())
    val items: State<List<TiendaItem>> = _items

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _statusMessage = mutableStateOf<String?>(null)
    val statusMessage: State<String?> = _statusMessage

    fun loadTiendaData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            _statusMessage.value = null
            try {
                val loadedPuntos = try {
                    getTiendaDataUseCase.getPuntos(forceRefresh)
                } catch (_: Exception) {
                    delay(400)
                    getTiendaDataUseCase.getPuntos(forceRefresh)
                }

                val loadedItems = try {
                    getTiendaDataUseCase.getItems(forceRefresh)
                } catch (_: Exception) {
                    delay(400)
                    getTiendaDataUseCase.getItems(forceRefresh)
                }

                _puntos.value = loadedPuntos
                _items.value = loadedItems
            } catch (e: Exception) {
                _statusMessage.value = e.localizedMessage ?: "Sin conexión para cargar la tienda"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onItemClick(item: TiendaItem) {
        viewModelScope.launch {
            _statusMessage.value = null
            try {
                if (item.owned) {
                    // Ya comprado: se puede equipar/usar incluso sin internet
                    getTiendaDataUseCase.equiparItem(item.id)
                    _items.value = _items.value.map {
                        it.copy(isEquipped = it.id == item.id)
                    }
                    _statusMessage.value = "Equipado: ${item.title}"
                    onTiendaUpdated()
                } else {
                    // No comprado: requiere internet para realizar la compra en el servidor
                    getTiendaDataUseCase.comprarItem(item.id)
                    _puntos.value = getTiendaDataUseCase.getPuntos(forceRefresh = false)
                    _items.value = getTiendaDataUseCase.getItems(forceRefresh = false)
                    _statusMessage.value = "Compra realizada"
                    onTiendaUpdated()
                }
            } catch (_: Exception) {
                _statusMessage.value = if (!item.owned) {
                    "Conéctate a internet para comprar este artículo"
                } else {
                    "No se pudo sincronizar el cambio ahora"
                }
            }
        }
    }

    fun onSessionLoggedOut() {
        viewModelScope.launch {
            getTiendaDataUseCase.clearCache()
            _puntos.value = "0"
            _items.value = emptyList()
            _statusMessage.value = null
        }
    }
}