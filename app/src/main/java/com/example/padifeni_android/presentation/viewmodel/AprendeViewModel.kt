package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.usecase.GetAprendeFilterDataUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ViewType { GRID, LIST }

class AprendeViewModel(
    private val useCase: GetAprendeFilterDataUseCase
) : ViewModel() {

    private val _allItems = mutableStateOf<List<AprendeItem>>(emptyList())
    private val _filteredItems = mutableStateOf<List<AprendeItem>>(emptyList())
    val items: State<List<AprendeItem>> = _filteredItems

    private val _categories = mutableStateOf<List<AprendeCategory>>(emptyList())
    val categories: State<List<AprendeCategory>> = _categories

    private val _selectedCategories = mutableStateOf<Set<String>>(setOf("todo"))
    val selectedCategories: State<Set<String>> = _selectedCategories

    private val _viewType = mutableStateOf(ViewType.GRID)
    val viewType: State<ViewType> = _viewType

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    fun loadData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val loadedItems = try {
                    useCase.getItems(forceRefresh)
                } catch (_: Exception) {
                    delay(600)
                    useCase.getItems(forceRefresh)
                }

                val loadedCategories = useCase.getCategories()

                _allItems.value = loadedItems
                _categories.value = loadedCategories
                applyFilters(_selectedCategories.value)
            } catch (e: Exception) {
                _allItems.value = emptyList()
                _filteredItems.value = emptyList()
                _errorMessage.value = e.localizedMessage ?: "Error al cargar el vocabulario"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onSessionLoggedOut() {
        viewModelScope.launch {
            useCase.clearCache()
            _allItems.value = emptyList()
            _filteredItems.value = emptyList()
            _errorMessage.value = null
        }
    }

    fun toggleCategorySelection(categoryId: String) {
        val current = _selectedCategories.value.toMutableSet()

        if (categoryId == "todo") {
            // Si selecciona "Todo", limpiamos y dejamos solo "todo"
            _selectedCategories.value = setOf("todo")
        } else {
            // Quitamos "todo" si se selecciona una categoría específica
            current.remove("todo")

            if (current.contains(categoryId)) {
                current.remove(categoryId)
                // Si se queda sin nada seleccionado, por defecto volvemos a "todo"
                if (current.isEmpty()) current.add("todo")
            } else {
                current.add(categoryId)
            }
            _selectedCategories.value = current
        }
        applyFilters(_selectedCategories.value)
    }

    private fun applyFilters(selected: Set<String>) {
        _filteredItems.value = if (selected.contains("todo") || selected.isEmpty()) {
            _allItems.value
        } else {
            // Muestra los elementos que pertenezcan a cualquiera de las categorías seleccionadas
            _allItems.value.filter { it.category in selected }
        }
    }

    fun setViewType(type: ViewType) {
        _viewType.value = type
    }
}