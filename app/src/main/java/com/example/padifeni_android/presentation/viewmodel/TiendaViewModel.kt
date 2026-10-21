package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.domain.usecase.GetTiendaDataUseCase
import kotlinx.coroutines.launch

class TiendaViewModel(
    private val getTiendaDataUseCase: GetTiendaDataUseCase
) : ViewModel() {

    private val _puntos = mutableStateOf("0")
    val puntos: State<String> = _puntos

    private val _items = mutableStateOf<List<TiendaItem>>(emptyList())
    val items: State<List<TiendaItem>> = _items

    init {
        loadTiendaData()
    }

    fun loadTiendaData() {
        viewModelScope.launch {
            _puntos.value = getTiendaDataUseCase.getPuntos()
            _items.value = getTiendaDataUseCase.getItems()
        }
    }
}