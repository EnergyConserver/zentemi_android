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

/** Modos de visualización disponibles para el catálogo de vocabulario en Aprende. */
enum class ViewType { GRID, LIST }

/**
 * ViewModel del módulo Aprende que gestiona la carga del catálogo de vocabulario,
 * el filtrado por categorías y la alternancia entre vista en cuadrícula o lista.
 *
 * @property useCase Caso de uso para obtener vocabulario, categorías y limpiar caché.
 */
class AprendeViewModel(
    private val useCase: GetAprendeFilterDataUseCase
) : ViewModel() {

    private val _allItems = mutableStateOf<List<AprendeItem>>(emptyList())
    private val _filteredItems = mutableStateOf<List<AprendeItem>>(emptyList())
    /** Lista filtrada de elementos de vocabulario actualmente visible en pantalla. */
    val items: State<List<AprendeItem>> = _filteredItems

    private val _categories = mutableStateOf<List<AprendeCategory>>(emptyList())
    /** Categorías disponibles para el selector de filtros. */
    val categories: State<List<AprendeCategory>> = _categories

    private val _selectedCategories = mutableStateOf<Set<String>>(setOf("todo"))
    /** Conjunto de IDs de categorías activas (por defecto `"todo"`). */
    val selectedCategories: State<Set<String>> = _selectedCategories

    private val _viewType = mutableStateOf(ViewType.GRID)
    /** Tipo de diseño actual (`GRID` o `LIST`). */
    val viewType: State<ViewType> = _viewType

    private val _isLoading = mutableStateOf(false)
    /** Indica si se está cargando el catálogo. */
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    /** Mensaje de error cuando falla la descarga sin caché de respaldo. */
    val errorMessage: State<String?> = _errorMessage

    /** Carga el vocabulario y categorías (reintentando una vez tras `600 ms` si falla). */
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

    /** Limpia la caché local y restablece el estado en memoria al cerrar sesión. */
    fun onSessionLoggedOut() {
        viewModelScope.launch {
            useCase.clearCache()
            _allItems.value = emptyList()
            _filteredItems.value = emptyList()
            _errorMessage.value = null
        }
    }

    /** Alterna la selección de [categoryId]; si no queda ninguna activa, vuelve a `"todo"`. */
    fun toggleCategorySelection(categoryId: String) {
        val current = _selectedCategories.value.toMutableSet()

        if (categoryId == "todo") {
            _selectedCategories.value = setOf("todo")
        } else {
            current.remove("todo")

            if (current.contains(categoryId)) {
                current.remove(categoryId)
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
            _allItems.value.filter { it.category in selected }
        }
    }

    /** Cambia el modo de visualización entre [ViewType.GRID] y [ViewType.LIST]. */
    fun setViewType(type: ViewType) {
        _viewType.value = type
    }
}