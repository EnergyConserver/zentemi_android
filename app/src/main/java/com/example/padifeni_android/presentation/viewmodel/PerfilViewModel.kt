package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.PerfilUser
import com.example.padifeni_android.domain.usecase.GetPerfilDataUseCase
import kotlinx.coroutines.launch

class PerfilViewModel(
    private val getPerfilDataUseCase: GetPerfilDataUseCase
) : ViewModel() {

    private val _perfil = mutableStateOf<PerfilUser?>(null)
    val perfil: State<PerfilUser?> = _perfil

    init {
        loadPerfilData()
    }

    fun loadPerfilData() {
        viewModelScope.launch {
            _perfil.value = getPerfilDataUseCase()
        }
    }
}