package com.example.padifeni_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.padifeni_android.data.datasource.AuthLocalDataSource
import com.example.padifeni_android.data.local.AprendeCacheManager
import com.example.padifeni_android.data.local.LocalMediaRepository
import com.example.padifeni_android.data.local.PerfilCacheManager
import com.example.padifeni_android.data.local.TiendaCacheManager
import com.example.padifeni_android.data.remote.RetrofitClient
import com.example.padifeni_android.data.remote.SessionManager
import com.example.padifeni_android.data.remote.SupabaseClientInstance
import com.example.padifeni_android.data.repository.AprendeRepositoryImpl
import com.example.padifeni_android.data.repository.PartidaRepositoryImpl
import com.example.padifeni_android.data.repository.PerfilRepositoryImpl
import com.example.padifeni_android.data.repository.TiendaRepositoryImpl
import com.example.padifeni_android.domain.model.RankingPlayer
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
import com.example.padifeni_android.presentation.view.PartidaTerminadaScreen
import com.example.padifeni_android.presentation.view.PerfilScreen
import com.example.padifeni_android.presentation.view.SalaEsperaScreen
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
                        val repository = AprendeRepositoryImpl(
                            RetrofitClient.apiService,
                            mediaRepository,
                            cacheManager
                        )
                        val useCase = GetAprendeFilterDataUseCase(repository)
                        return AprendeViewModel(useCase) as T
                    }
                }
            )

            val perfilViewModel: PerfilViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        val cacheManager = PerfilCacheManager(applicationContext)
                        val tiendaCacheManager = TiendaCacheManager(applicationContext)
                        val tiendaRepository = TiendaRepositoryImpl(
                            applicationContext,
                            RetrofitClient.apiService,
                            tiendaCacheManager
                        )
                        val repository = PerfilRepositoryImpl(
                            apiService = RetrofitClient.apiService,
                            cacheManager = cacheManager,
                            tiendaRepository = tiendaRepository
                        )
                        val useCase = GetPerfilDataUseCase(repository)
                        return PerfilViewModel(useCase) as T
                    }
                }
            )

            val tiendaViewModel: TiendaViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        val cacheManager = TiendaCacheManager(applicationContext)
                        val repository = TiendaRepositoryImpl(
                            applicationContext,
                            RetrofitClient.apiService,
                            cacheManager
                        )
                        val useCase = GetTiendaDataUseCase(repository)
                        return TiendaViewModel(
                            getTiendaDataUseCase = useCase,
                            onTiendaUpdated = {
                                perfilViewModel.loadPerfilData(forceRefresh = true)
                            }
                        ) as T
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
                                    saveTokenLocally = { _ ->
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
                            aprendeViewModel.loadData(forceRefresh = true)
                            perfilViewModel.loadPerfilData(forceRefresh = true)
                            tiendaViewModel.loadTiendaData(forceRefresh = true)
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
                            aprendeViewModel.loadData(forceRefresh = true)
                            perfilViewModel.loadPerfilData(forceRefresh = true)
                            tiendaViewModel.loadTiendaData(forceRefresh = true)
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
                    JuegaScreen(
                        navController = navController,
                        viewModel = viewModel
                    )
                }

                composable("sala_espera/{pin}/{esHost}") { backStackEntry ->
                    val pin = backStackEntry.arguments?.getString("pin") ?: ""
                    val esHost = backStackEntry.arguments?.getString("esHost")?.toBoolean() ?: false

                    SalaEsperaScreen(
                        navController = navController,
                        pinSala = pin,
                        esHost = esHost,
                        onIniciarPartida = {
                            navController.navigate("partida_en_curso/$pin")
                        },
                        onSalirSala = {
                            navController.popBackStack("juega", inclusive = false)
                        }
                    )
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

                composable("partida_terminada") {
                    PartidaTerminadaScreen(
                        puntuacionFinal = 6932,
                        ranking = listOf(
                            RankingPlayer(
                                puesto = 1,
                                nombre = "7F600642",
                                puntos = 6932,
                                esUsuario = true
                            )
                        ),
                        onVolverAJuega = {
                            navController.navigate("juega") {
                                popUpTo("juega") { inclusive = true }
                            }
                        }
                    )
                }

                composable("tienda") {
                    TiendaScreen(
                        viewModel = tiendaViewModel,
                        navController = navController
                    )
                }

                composable("perfil") {
                    PerfilScreen(
                        viewModel = perfilViewModel,
                        navController = navController,
                        onCerrarSesionClick = {
                            aprendeViewModel.onSessionLoggedOut()
                            perfilViewModel.onSessionLoggedOut()
                            tiendaViewModel.onSessionLoggedOut()
                            runBlocking {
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