package com.example.padifeni_android.domain.repository

import com.example.padifeni_android.domain.model.PerfilUser

interface PerfilRepository {
    suspend fun getPerfilData(forceRefresh: Boolean = false): PerfilUser
    suspend fun clearCache()
}