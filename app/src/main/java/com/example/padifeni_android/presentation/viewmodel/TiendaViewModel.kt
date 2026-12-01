package com.example.padifeni_android.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.domain.usecase.GetTiendaDataUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * ViewModel de la Tienda que administra el saldo de monedas, el catálogo de diseños de cartas
 * y las acciones de compra y equipación.
 *
 * @property getTiendaDataUseCase Caso de uso con las operaciones de tienda.
 * @property onTiendaUpdated Callback invocado tras comprar o equipar para sincronizar el perfil.
 */
class TiendaViewModel(
    private val getTiendaDataUseCase: GetTiendaDataUseCase,
    private val onTiendaUpdated: () -> Unit = {}
) : ViewModel() {

    private val _puntos = mutableStateOf("0")
    /** Saldo disponible formateado en pantalla. */
    val puntos: State<String> = _puntos

    private val _items = mutableStateOf<List<TiendaItem>>(emptyList())
    /** Catálogo actual de artículos mostrados en la cuadrícula. */
    val items: State<List<TiendaItem>> = _items

    private val _isLoading = mutableStateOf(false)
    /** Indica si la tienda está cargando datos. */
    val isLoading: State<Boolean> = _isLoading

    private val _statusMessage = mutableStateOf<String?>(null)
    /** Banner informativo tras comprar, equipar o producirse un error de red. */
    val statusMessage: State<String?> = _statusMessage

    private var loadJob: Job? = null

    /** Carga puntos y artículos con reintento tras `400 ms` ante fallos transitorios. */
    fun loadTiendaData(forceRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _isLoading.value = true
            _statusMessage.value = null
            try {
                val loadedPuntos = try {
                    getTiendaDataUseCase.getPuntos(forceRefresh)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    delay(400)
                    getTiendaDataUseCase.getPuntos(forceRefresh)
                }

                val loadedItems = try {
                    getTiendaDataUseCase.getItems(forceRefresh)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    delay(400)
                    getTiendaDataUseCase.getItems(forceRefresh)
                }

                _puntos.value = loadedPuntos
                _items.value = loadedItems
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = e.localizedMessage ?: "Sin conexión para cargar la tienda"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Equipa [item] si ya pertenece al usuario o inicia su compra en el servidor si aún no es propio. */
    fun onItemClick(item: TiendaItem) {
        viewModelScope.launch {
            _statusMessage.value = null
            try {
                if (item.owned) {
                    getTiendaDataUseCase.equiparItem(item.id)
                    _items.value = _items.value.map {
                        it.copy(isEquipped = it.id == item.id)
                    }
                    _statusMessage.value = "Equipado: ${item.title}"
                    onTiendaUpdated()
                } else {
                    getTiendaDataUseCase.comprarItem(item.id)
                    _puntos.value = getTiendaDataUseCase.getPuntos(forceRefresh = true)
                    _items.value = getTiendaDataUseCase.getItems(forceRefresh = true)
                    _statusMessage.value = "Compra realizada"
                    onTiendaUpdated()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = resolveStoreActionError(
                    error = e,
                    item = item,
                    availablePoints = _puntos.value.toIntOrNull()
                )
                if (e is HttpException && e.code() == 409 && !item.owned) {
                    runCatching {
                        _puntos.value = getTiendaDataUseCase.getPuntos(forceRefresh = true)
                        _items.value = getTiendaDataUseCase.getItems(forceRefresh = true)
                    }
                }
                _statusMessage.value = message
            }
        }
    }

    /** Limpia la caché local y restablece el estado de tienda al cerrar sesión. */
    fun onSessionLoggedOut() {
        loadJob?.cancel()
        viewModelScope.launch {
            getTiendaDataUseCase.clearCache()
            _puntos.value = "0"
            _items.value = emptyList()
            _statusMessage.value = null
        }
    }

    internal companion object {
        /** Traduce errores HTTP o de red al intentar comprar o equipar un artículo de tienda. */
        fun resolveStoreActionError(
            error: Throwable,
            item: TiendaItem,
            availablePoints: Int?
        ): String {
            if (error is HttpException) {
                val errorBody = runCatching { error.response()?.errorBody()?.string() }
                    .getOrNull()
                    .orEmpty()
                    .lowercase()
                return when (error.code()) {
                    409 -> when {
                        errorBody.contains("price") ->
                            "El precio del artículo cambió, catálogo actualizado"
                        else ->
                            "No tienes suficientes puntos para comprar este artículo"
                    }
                    401, 403 -> "Tu sesión expiró. Vuelve a iniciar sesión."
                    404 -> if (item.owned) {
                        "No se encontró el artículo en tu inventario"
                    } else {
                        "Artículo no disponible en la tienda"
                    }
                    else -> if (item.owned) {
                        "No se pudo equipar el artículo en el servidor"
                    } else {
                        "No se pudo completar la compra en el servidor"
                    }
                }
            }

            if (error is IOException) {
                if (!item.owned && availablePoints != null && availablePoints < item.price) {
                    return "No tienes suficientes puntos para comprar este artículo"
                }
                return if (!item.owned) {
                    "Conéctate a internet para comprar este artículo"
                } else {
                    "Conéctate a internet para equipar este artículo"
                }
            }

            return if (!item.owned) {
                "No se pudo completar la compra"
            } else {
                "No se pudo sincronizar el cambio ahora"
            }
        }
    }
}