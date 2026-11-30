package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.PerfilUser

/**
 * Contrato para consultar y limpiar los datos de perfil del usuario.
 */
interface PerfilRepository {
    /** Obtiene los datos del perfil, usando caché salvo que [forceRefresh] sea `true`. */
    suspend fun getPerfilData(forceRefresh: Boolean = false): PerfilUser
    /** Elimina la caché local del perfil. */
    suspend fun clearCache()
}