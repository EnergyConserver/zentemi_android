package com.example.padifeni_android.data.datasource

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/**
 * Fuente de datos local basada en Preferences DataStore (`"settings"`) que persiste
 * el estado de sesión autenticada en el dispositivo.
 *
 * @property context Contexto de aplicación usado para abrir DataStore.
 */
class AuthLocalDataSource(private val context: Context) {
    companion object {
        private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
    }

    /** Flujo reactivo que indica si el usuario mantiene una sesión activa guardada. */
    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_LOGGED_IN_KEY] ?: false
        }

    /** Actualiza el indicador persistente de sesión iniciada ([loggedIn]). */
    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN_KEY] = loggedIn
        }
    }
}