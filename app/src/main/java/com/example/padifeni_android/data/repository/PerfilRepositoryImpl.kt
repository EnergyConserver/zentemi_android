package com.example.padifeni_android.data.repository

import com.example.padifeni_android.data.remote.ZentemiApiService
import com.example.padifeni_android.domain.model.PerfilUser
import com.example.padifeni_android.domain.repository.PerfilRepository

class PerfilRepositoryImpl(
    private val apiService: ZentemiApiService
) : PerfilRepository {
    override suspend fun getPerfilData(): PerfilUser {
        val account = apiService.getAccount()

        return PerfilUser(
            nombre = account.name ?: account.email ?: "Usuario PadiFeni",
            miembroDesde = if (account.createdAt.length >= 10) account.createdAt.take(10) else "Reciente",
            puntajeTotal = account.totalScore.toString(),
            monedas = account.coins.toString(),
            articuloEquipado = "Ninguno" // Se actualizará próximamente al conectar el inventario
        )
    }
}