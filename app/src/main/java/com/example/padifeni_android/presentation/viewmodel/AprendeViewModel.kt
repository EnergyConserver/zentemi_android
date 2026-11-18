package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.AprendeCategory
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.domain.usecase.GetAprendeFilterDataUseCase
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

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _allItems.value = useCase.getItems()
            _categories.value = useCase.getCategories()
            applyFilters(_selectedCategories.value)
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