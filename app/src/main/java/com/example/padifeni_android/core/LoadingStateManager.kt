package com.example.padifeni_android.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/**
 * Gestor global del estado de carga de la aplicación.
 *
 * Mantiene un conteo de operaciones concurrentes activas para mostrar u ocultar
 * la pantalla global de carga sin parpadeos cuando varias tareas se solapan.
 */
object LoadingStateManager {
    private var activeTasksCount by mutableIntStateOf(0)

    /** Mensaje opcional mostrado debajo de "Cargando". */
    var message by mutableStateOf<String?>(null)
        private set

    /** Indica si existe al menos una operación de carga activa. */
    val isLoading: Boolean
        get() = activeTasksCount > 0

    /** Incrementa el contador de cargas activas y actualiza el [message] opcional. */
    fun beginLoading(message: String? = null) {
        activeTasksCount++
        if (!message.isNullOrBlank()) {
            this.message = message
        }
    }

    /** Decrementa el contador de cargas activas y limpia el mensaje al llegar a cero. */
    fun endLoading() {
        activeTasksCount = (activeTasksCount - 1).coerceAtLeast(0)
        if (activeTasksCount == 0) {
            message = null
        }
    }

    /** Ejecuta [block] manteniendo activo el estado global de carga hasta su finalización. */
    suspend inline fun <T> perform(
        message: String? = null,
        crossinline block: suspend () -> T
    ): T {
        withContext(Dispatchers.Main.immediate) {
            beginLoading(message)
        }
        return try {
            block()
        } finally {
            withContext(NonCancellable + Dispatchers.Main.immediate) {
                endLoading()
            }
        }
    }
}
