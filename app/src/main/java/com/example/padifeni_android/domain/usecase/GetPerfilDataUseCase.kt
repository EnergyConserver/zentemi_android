package com.example.padifeni_android.domain.usecase

import com.example.padifeni_android.domain.model.PerfilUser
import com.example.padifeni_android.domain.repository.PerfilRepository

/**
 * Caso de uso para obtener los datos del perfil del usuario y gestionar su caché.
 *
 * @property repository Repositorio encargado de consultar el perfil.
 */
class GetPerfilDataUseCase(private val repository: PerfilRepository) {
    /** Obtiene el perfil del usuario, forzando sincronización remota si [forceRefresh] es `true`. */
    suspend operator fun invoke(forceRefresh: Boolean = false): PerfilUser {
        return repository.getPerfilData(forceRefresh)
    }

    /** Limpia la caché local del perfil al cerrar sesión. */
    suspend fun clearCache() {
        repository.clearCache()
    }
}