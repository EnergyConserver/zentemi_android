package com.example.padifeni_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.padifeni_android.core.LoadingStateManager
import com.example.padifeni_android.data.datasource.AuthLocalDataSource
import com.example.padifeni_android.data.local.AprendeCacheManager
import com.example.padifeni_android.data.local.LocalAudioPlayer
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
import com.example.padifeni_android.domain.model.EstadoFlujoJuego
import com.example.padifeni_android.domain.usecase.GetAprendeFilterDataUseCase
import com.example.padifeni_android.domain.usecase.GetPerfilDataUseCase
import com.example.padifeni_android.domain.usecase.GetTiendaDataUseCase
import com.example.padifeni_android.presentation.view.AprendeFiltroScreen
import com.example.padifeni_android.presentation.view.AprendeScreen
import com.example.padifeni_android.presentation.view.CrearCuentaScreen
import com.example.padifeni_android.presentation.view.IniciarSesionScreen
import com.example.padifeni_android.presentation.view.JuegaScreen
import com.example.padifeni_android.presentation.view.LoadingScreen
import com.example.padifeni_android.presentation.view.LocalLogoutAction
import com.example.padifeni_android.presentation.view.PartidaEnCursoScreen
import com.example.padifeni_android.presentation.view.PartidaTerminadaScreen
import com.example.padifeni_android.presentation.view.PerfilScreen
import com.example.padifeni_android.presentation.view.SalaEsperaScreen
import com.example.padifeni_android.presentation.view.SobreNosotrosScreen
import com.example.padifeni_android.presentation.view.TiendaScreen
import com.example.padifeni_android.presentation.viewmodel.AprendeViewModel
import com.example.padifeni_android.presentation.viewmodel.JuegaSessionViewModel
import com.example.padifeni_android.presentation.viewmodel.LoginViewModel
import com.example.padifeni_android.presentation.viewmodel.PerfilViewModel
import com.example.padifeni_android.presentation.viewmodel.RegisterViewModel
import com.example.padifeni_android.presentation.viewmodel.TiendaViewModel
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

/**
 * Actividad principal y punto de entrada de Zentemi.
 *
 * Resuelve el estado inicial de sesión desde [AuthLocalDataSource], instancia manualmente
 * los ViewModels globales (`AprendeViewModel`, `PerfilViewModel`, `TiendaViewModel`)
 * mediante `ViewModelProvider.Factory` y configura el grafo de navegación Compose,
 * incluyendo el subgrafo compartido `juega_flow` para [JuegaSessionViewModel].
 */
class MainActivity : ComponentActivity() {
      /** Inicializa el árbol Compose, la inyección manual y las rutas de navegación. */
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

            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val isScreenLoading = when (currentRoute) {
                "aprende" -> aprendeViewModel.isLoading.value
                "perfil" -> perfilViewModel.isLoading.value && perfilViewModel.perfil.value == null
                "tienda" -> tiendaViewModel.isLoading.value && tiendaViewModel.items.value.isEmpty()
                else -> false
            }
            val showGlobalLoading = LoadingStateManager.isLoading || isScreenLoading

            val performLogout: () -> Unit = {
                if (!LoadingStateManager.isLoading) {
                    coroutineScope.launch {
                        LoadingStateManager.perform("Cerrando sesión...") {
                            withContext(NonCancellable) {
                                SessionManager.setToken(null)
                                localDataSource.setLoggedIn(false)

                                aprendeViewModel.onSessionLoggedOut()
                                perfilViewModel.onSessionLoggedOut()
                                tiendaViewModel.onSessionLoggedOut()

                                val mediaRepo = LocalMediaRepository(applicationContext)
                                runCatching { AprendeCacheManager(applicationContext, mediaRepo).clearCache() }
                                runCatching { PerfilCacheManager(applicationContext).clearCache() }
                                runCatching { TiendaCacheManager(applicationContext).clearCache() }

                                try {
                                    SupabaseClientInstance.client.auth.signOut()
                                } catch (_: Exception) {
                                }
                                runCatching {
                                    SupabaseClientInstance.client.auth.clearSession()
                                }
                            }
                        }
                        navController.navigate("inicio") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            }

            CompositionLocalProvider(LocalLogoutAction provides performLogout) {
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = startScreen
                    ) {
                composable("inicio") {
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

                composable("tienda") {
                    TiendaScreen(
                        viewModel = tiendaViewModel,
                        navController = navController
                    )
                }

                composable("sobre_nosotros") {
                    SobreNosotrosScreen(
                        navController = navController
                    )
                }

                composable("perfil") {
                    PerfilScreen(
                        viewModel = perfilViewModel,
                        navController = navController,
                        onCerrarSesionClick = performLogout
                    )
                }
                navigation(
                    startDestination = "juega",
                    route = "juega_flow"
                ) {
                    composable("juega") { backStackEntry ->
                        val parentEntry = remember(backStackEntry) {
                            navController.getBackStackEntry("juega_flow")
                        }
                        val juegaSessionViewModel: JuegaSessionViewModel = viewModel(
                            viewModelStoreOwner = parentEntry,
                            factory = object : ViewModelProvider.Factory {
                                @Suppress("UNCHECKED_CAST")
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    val mediaRepository = LocalMediaRepository(applicationContext)
                                    val audioPlayer =
                                        LocalAudioPlayer(applicationContext, mediaRepository)
                                    val partidaRepository = PartidaRepositoryImpl(RetrofitClient.apiService)
                                    val tiendaCacheManager = TiendaCacheManager(applicationContext)
                                    val tiendaRepository = TiendaRepositoryImpl(
                                        applicationContext,
                                        RetrofitClient.apiService,
                                        tiendaCacheManager
                                    )
                                    val aprendeCacheManager = AprendeCacheManager(applicationContext, mediaRepository)
                                    val aprendeRepository = AprendeRepositoryImpl(
                                        RetrofitClient.apiService,
                                        mediaRepository,
                                        aprendeCacheManager
                                    )
                                    return JuegaSessionViewModel(
                                        repository = partidaRepository,
                                        apiService = RetrofitClient.apiService,
                                        mediaRepository = mediaRepository,
                                        audioPlayer = audioPlayer,
                                        tiendaRepository = tiendaRepository,
                                        aprendeRepository = aprendeRepository
                                    ) as T
                                }
                            }
                        )

                        JuegaScreen(
                            navController = navController,
                            viewModel = juegaSessionViewModel
                        )
                    }

                    composable("sala_espera") { backStackEntry ->
                        val parentEntry = remember(backStackEntry) {
                            navController.getBackStackEntry("juega_flow")
                        }
                        val juegaSessionViewModel: JuegaSessionViewModel = viewModel(parentEntry)
                        val state = juegaSessionViewModel.state.value

                        LaunchedEffect(state.flujo) {
                            if (state.flujo == EstadoFlujoJuego.EN_CURSO) {
                                navController.navigate("partida_en_curso") {
                                    popUpTo("sala_espera") { inclusive = true }
                                }
                            }
                        }

                        SalaEsperaScreen(
                            navController = navController,
                            pinSala = state.joinCode,
                            esHost = state.esHost,
                            jugadoresConectados = state.jugadoresConectados,
                            estadoConexion = state.estadoConexion,
                            onIniciarPartida = { juegaSessionViewModel.iniciarPartida() },
                            onSalirSala = {
                                juegaSessionViewModel.salirDePartida()
                                navController.popBackStack("juega", inclusive = false)
                            }
                        )
                    }

                    composable("partida_en_curso") { backStackEntry ->
                        val parentEntry = remember(backStackEntry) {
                            navController.getBackStackEntry("juega_flow")
                        }
                        val juegaSessionViewModel: JuegaSessionViewModel = viewModel(parentEntry)
                        val state = juegaSessionViewModel.state.value

                        LaunchedEffect(state.flujo) {
                            if (state.flujo == EstadoFlujoJuego.TERMINADA) {
                                perfilViewModel.loadPerfilData(forceRefresh = true)
                                tiendaViewModel.loadTiendaData(forceRefresh = true)
                                navController.navigate("partida_terminada") {
                                    popUpTo("partida_en_curso") { inclusive = true }
                                }
                            }
                        }

                        PartidaEnCursoScreen(
                            navController = navController,
                            viewModel = juegaSessionViewModel
                        )
                    }

                    composable("partida_terminada") { backStackEntry ->
                        val parentEntry = remember(backStackEntry) {
                            navController.getBackStackEntry("juega_flow")
                        }
                        val juegaSessionViewModel: JuegaSessionViewModel = viewModel(parentEntry)
                        val state = juegaSessionViewModel.state.value

                        PartidaTerminadaScreen(
                            puntuacionFinal = state.tusPuntos,
                            ranking = state.rankingFinal,
                            onVolverAJuega = {
                                juegaSessionViewModel.salirDePartida()
                                navController.navigate("juega") {
                                    popUpTo("juega") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }

                AnimatedVisibility(
                    visible = showGlobalLoading,
                    enter = fadeIn(animationSpec = tween(durationMillis = 220)),
                    exit = fadeOut(animationSpec = tween(durationMillis = 220))
                ) {
                    LoadingScreen(message = LoadingStateManager.message)
                }
            }
            }
        }
    }
}