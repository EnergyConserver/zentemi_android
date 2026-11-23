package com.example.padifeni_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.padifeni_android.data.datasource.AuthLocalDataSource
import com.example.padifeni_android.data.local.AprendeCacheManager
import com.example.padifeni_android.data.local.LocalMediaRepository
import com.example.padifeni_android.data.local.PerfilCacheManager
import com.example.padifeni_android.data.remote.RetrofitClient
import com.example.padifeni_android.data.remote.SessionManager
import com.example.padifeni_android.data.remote.SupabaseClientInstance
import com.example.padifeni_android.data.repository.AprendeRepositoryImpl
import com.example.padifeni_android.data.repository.PartidaRepositoryImpl
import com.example.padifeni_android.data.repository.PerfilRepositoryImpl
import com.example.padifeni_android.data.repository.TiendaRepositoryImpl
import com.example.padifeni_android.domain.usecase.GetAprendeFilterDataUseCase
import com.example.padifeni_android.domain.usecase.GetPartidaDataUseCase
import com.example.padifeni_android.domain.usecase.GetPerfilDataUseCase
import com.example.padifeni_android.domain.usecase.GetTiendaDataUseCase
import com.example.padifeni_android.presentation.view.AprendeFiltroScreen
import com.example.padifeni_android.presentation.view.AprendeScreen
import com.example.padifeni_android.presentation.view.CrearCuentaScreen
import com.example.padifeni_android.presentation.view.IniciarSesionScreen
import com.example.padifeni_android.presentation.view.JuegaScreen
import com.example.padifeni_android.presentation.view.PartidaEnCursoScreen
import com.example.padifeni_android.presentation.view.PerfilScreen
import com.example.padifeni_android.presentation.view.TiendaScreen
import com.example.padifeni_android.presentation.viewmodel.AprendeViewModel
import com.example.padifeni_android.presentation.viewmodel.CrearPartidaViewModel
import com.example.padifeni_android.presentation.viewmodel.LoginViewModel
import com.example.padifeni_android.presentation.viewmodel.PartidaViewModel
import com.example.padifeni_android.presentation.viewmodel.PerfilViewModel
import com.example.padifeni_android.presentation.viewmodel.RegisterViewModel
import com.example.padifeni_android.presentation.viewmodel.TiendaViewModel
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val localDataSource = AuthLocalDataSource(applicationContext)
        val isLoggedIn = runBlocking {
            localDataSource.isLoggedIn.first()
        }
        val startScreen = if (isLoggedIn) "aprende" else "inicio"

        setContent {
            val navController = rememberNavController()
            val coroutineScope = rememberCoroutineScope()

            val aprendeViewModel: AprendeViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        val mediaRepository = LocalMediaRepository(applicationContext)
                        val cacheManager = AprendeCacheManager(applicationContext, mediaRepository)
                        val repository = AprendeRepositoryImpl(RetrofitClient.apiService, mediaRepository, cacheManager)
                        val useCase = GetAprendeFilterDataUseCase(repository)
                        return AprendeViewModel(useCase) as T
                    }
                }
            )

            NavHost(
                navController = navController,
                startDestination = startScreen
            ) {
                composable("inicio") {
                    val localDataSource = AuthLocalDataSource(applicationContext)

                    val viewModel: LoginViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return LoginViewModel(
                                    saveTokenLocally = { token ->
                                        localDataSource.setLoggedIn(true)
                                    }
                                ) as T
                            }
                        }
                    )

                    IniciarSesionScreen(
                        viewModel = viewModel,
                        onCrearCuentaClick = { navController.navigate("crear_cuenta") },
                        onLoginSuccess = {
                            navController.navigate("aprende") {
                                popUpTo("inicio") { inclusive = true }
                            }
                        }
                    )
                }
                composable("crear_cuenta") {
                    val localDataSource = AuthLocalDataSource(applicationContext)

                    val viewModel: RegisterViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return RegisterViewModel(
                                    saveSessionLocally = { _ ->
                                        localDataSource.setLoggedIn(true)
                                    }
                                ) as T
                            }
                        }
                    )

                    CrearCuentaScreen(
                        viewModel = viewModel,
                        onIniciarSesionClick = { navController.popBackStack() },
                        onRegistroSuccess = { _ ->
                            navController.navigate("aprende") {
                                popUpTo("inicio") { inclusive = true }
                            }
                        }
                    )
                }
                composable("aprende") {
                    AprendeScreen(
                        navController = navController,
                        viewModel = aprendeViewModel,
                        onMenuClick = { /* Acción para abrir tu menú lateral si lo tienes */ },
                        onFabClick = { navController.navigate("aprende_filtro") }
                    )
                }
                composable("aprende_filtro") {
                    AprendeFiltroScreen(
                        viewModel = aprendeViewModel,
                        navController = navController
                    )
                }
                composable("juega") {
                    val viewModel: CrearPartidaViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                val repository = PartidaRepositoryImpl()
                                return CrearPartidaViewModel(repository) as T
                            }
                        }
                    )
                    JuegaScreen(navController = navController, viewModel = viewModel)
                }
                composable("partida_en_curso/{pin}") { backStackEntry ->
                    val pin = backStackEntry.arguments?.getString("pin") ?: ""

                    val viewModel: PartidaViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                val repository = PartidaRepositoryImpl()
                                val useCase = GetPartidaDataUseCase(repository)
                                return PartidaViewModel(useCase) as T
                            }
                        }
                    )

                    PartidaEnCursoScreen(
                        navController = navController,
                        pinSala = pin,
                        viewModel = viewModel
                    )
                }
                composable("tienda") {
                    val viewModel: TiendaViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                val repository = TiendaRepositoryImpl()
                                val useCase = GetTiendaDataUseCase(repository)
                                return TiendaViewModel(useCase) as T
                            }
                        }
                    )

                    TiendaScreen(
                        viewModel = viewModel,
                        navController = navController
                    )
                }
                composable("perfil") {
                    val localDataSource = AuthLocalDataSource(applicationContext)

                    val viewModel: PerfilViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                val cacheManager = PerfilCacheManager(applicationContext)
                                val repository = PerfilRepositoryImpl(RetrofitClient.apiService, cacheManager)
                                val useCase = GetPerfilDataUseCase(repository)
                                return PerfilViewModel(useCase) as T
                            }
                        }
                    )

                    PerfilScreen(
                        viewModel = viewModel,
                        navController = navController,
                        onCerrarSesionClick = {
                            kotlinx.coroutines.runBlocking {
                                try {
                                    SupabaseClientInstance.client.auth.signOut()
                                } catch (e: Exception) {}
                                SessionManager.setToken(null)
                                localDataSource.setLoggedIn(false)
                            }
                            navController.navigate("inicio") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}