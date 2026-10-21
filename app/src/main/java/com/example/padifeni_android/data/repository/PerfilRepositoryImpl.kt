package com.example.padifeni_android.data.repository

import com.example.padifeni_android.domain.model.PerfilUser
import com.example.padifeni_android.domain.repository.PerfilRepository

class PerfilRepositoryImpl : PerfilRepository {
    override suspend fun getPerfilData(): PerfilUser {
        // Datos simulados idénticos a tu diseño de referencia, listos para conectar al backend
        return PerfilUser(
            nombre = "Nathaly de los Santos",
            ubicacion = "Puebla",
            puntajeTotal = "10,000",
            ultimaPuntuacion = "10,000"
        )
    }
}