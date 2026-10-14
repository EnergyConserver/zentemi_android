package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.usecase.GetAprendeItemsUseCase
import kotlinx.coroutines.launch

class AprendeViewModel(
    private val getAprendeItemsUseCase: GetAprendeItemsUseCase
) : ViewModel() {

    private val _items = mutableStateOf<List<AprendeItem>>(emptyList())
    val items: State<List<AprendeItem>> = _items

    init {
        loadItems()
    }

    fun loadItems() {
        viewModelScope.launch {
            _items.value = getAprendeItemsUseCase()
        }
    }
}