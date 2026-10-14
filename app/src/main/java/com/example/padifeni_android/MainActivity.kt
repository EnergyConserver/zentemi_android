package com.example.padifeni_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.padifeni_android.data.repository.AprendeRepositoryImpl
import com.example.padifeni_android.domain.usecase.GetAprendeItemsUseCase
import com.example.padifeni_android.presentation.view.AprendeScreen
import com.example.padifeni_android.presentation.view.CrearCuentaScreen
import com.example.padifeni_android.presentation.view.IniciarSesionScreen
import com.example.padifeni_android.presentation.viewmodel.AprendeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = "inicio"
            ) {
                composable("inicio") {
                    IniciarSesionScreen(
                        onCrearCuentaClick = { navController.navigate("crear_cuenta") },
                        onLoginSuccess = {
                            navController.navigate("aprende") { popUpTo("inicio") {inclusive = true} }
                        }
                    )
                }
                composable("crear_cuenta") {
                    CrearCuentaScreen(
                        onIniciarSesionClick = { navController.popBackStack() }
                    )
                }
                composable("aprende") {
                    // Inicializamos manualmente las dependencias de Clean Architecture por ahora
                    val repository = AprendeRepositoryImpl()
                    val useCase = GetAprendeItemsUseCase(repository)
                    val viewModel = AprendeViewModel(useCase)

                    AprendeScreen(
                        viewModel = viewModel,
                        onMenuClick = { /* Acción para abrir tu menú lateral si lo tienes */ },
                        onFabClick = { /* Acción para el botón flotante */ }
                    )
                }
            }
        }
    }
}