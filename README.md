# Zentemi (PadiFeni Android App)

Documentación técnica y funcional completa de la aplicación Android **Zentemi** ubicada en [`padifeni_android_app/`](padifeni_android_app/), diseñada para el aprendizaje interactivo de vocabulario **Yühmu (Otomí) – Español** con catálogo multimedia offline-first, tienda de cartas personalizables y partidas multijugador en tiempo real.

---

## Tabla de contenidos

1. [Resumen general](#resumen-general)
2. [Stack tecnológico y configuración de compilación](#stack-tecnológico-y-configuración-de-compilación)
3. [Estructura del proyecto](#estructura-del-proyecto)
4. [Inventario completo de componentes](#inventario-completo-de-componentes)
5. [Arquitectura y flujo de datos](#arquitectura-y-flujo-de-datos)
6. [Navegación y ciclo de sesión](#navegación-y-ciclo-de-sesión)
7. [Autenticación y capa de red](#autenticación-y-capa-de-red)
8. [Gestión de recursos multimedia locales y caché](#gestión-de-recursos-multimedia-locales-y-caché)
9. [Módulos funcionales](#módulos-funcionales)
   - [Aprende (Vocabulario y Filtros)](#1-aprende-vocabulario-y-filtros)
   - [Tienda e Inventario](#2-tienda-e-inventario)
   - [Mi Perfil](#3-mi-perfil)
   - [Juega (Multijugador en Tiempo Real)](#4-juega-multijugador-en-tiempo-real)
10. [Motor multimodal de rondas](#motor-multimodal-de-rondas)
11. [Pruebas y ejecución](#pruebas-y-ejecución)

---

## Resumen general

- **Nombre visible de la app**: `Zentemi` ([`strings.xml`](padifeni_android_app/app/src/main/res/values/strings.xml))
- **Nombre del proyecto Gradle**: `PadiFeni_Android` ([`settings.gradle.kts`](padifeni_android_app/settings.gradle.kts))
- **Package / Application ID**: `com.example.padifeni_android` ([`app/build.gradle.kts`](padifeni_android_app/app/build.gradle.kts))
- **Backend REST & WebSocket**: `https://api.padifeni.app/` ([`RetroFitClient.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/RetroFitClient.kt))
- **Proveedor de identidad**: Supabase Auth + Postgrest ([`SupabaseClientInstance.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/SupabaseClientInstance.kt))

La aplicación permite a los usuarios:
- Registrarse o iniciar sesión mediante correo y contraseña con respaldo en Supabase Auth y sincronización automática con el backend en Go (`POST v1/account/bootstrap`).
- Explorar un catálogo de vocabulario **Yühmu / Español** organizado por 8 secciones temáticas (`Alimentos`, `Animales`, `Familia`, `Adjetivos/Colores`, `Números`, `Objetos`, `Cuerpo` y `Clima`), con reproducción de audio local (`.m4a`), imágenes locales y vista en cuadrícula o lista.
- Consultar su perfil, puntuación total y monedas, así como comprar o equipar diseños de cartas en la **Tienda**.
- Crear o unirse a partidas multijugador en tiempo real mediante código PIN de 6 caracteres sobre WebSockets (`wss://api.padifeni.app/v1/gamesession/ws`), con rondas multimodales (texto, imagen y audio en pregunta; imagen y texto en cartas de respuesta), temporizador sincronizado con el servidor y clasificación final.

---

## Stack tecnológico y configuración de compilación

Definido en [`gradle/libs.versions.toml`](padifeni_android_app/gradle/libs.versions.toml), [`build.gradle.kts`](padifeni_android_app/build.gradle.kts), [`gradle.properties`](padifeni_android_app/gradle.properties) y [`app/build.gradle.kts`](padifeni_android_app/app/build.gradle.kts):

| Componente | Versión / Detalle |
| --- | --- |
| **Android Gradle Plugin (AGP)** | `9.5.3` |
| **Kotlin** | `2.2.10` (`kotlin-compose` y `kotlin("plugin.serialization")`) |
| **SDK** | `minSdk = 26`, `compileSdk = 37`, `targetSdk = 37` |
| **JVM Target** | `JavaVersion.VERSION_11` |
| **UI** | Jetpack Compose (`compose-bom:2026.02.01`), Material 3, Navigation Compose `2.10.2` |
| **Tipografía** | Familia `Supreme` (`supreme_variable.ttf` y variantes `.otf` en `res/font/`) |
| **Red REST & WebSocket** | Retrofit `2.9.0` (`converter-gson`), OkHttp `4.11.0` (`logging-interceptor`) |
| **Auth / BaaS** | Supabase Kotlin SDK BOM `3.0.0` (`auth-kt`, `postgrest-kt`) + Ktor Android `3.0.0` |
| **Persistencia local** | `androidx.datastore:datastore-preferences:1.2.1` + caché JSON en `filesDir` |
| **Pruebas** | JUnit `4.13.2`, AndroidX JUnit `1.3.0`, Espresso `3.7.0`, Compose UI Test |

### Permisos y seguridad de red

- [`AndroidManifest.xml`](padifeni_android_app/app/src/main/AndroidManifest.xml): declara `android.permission.INTERNET`, `windowSoftInputMode="adjustResize"`, `allowBackup="true"` y vincula `@xml/network_security_config`, `@xml/backup_rules` y `@xml/data_extraction_rules`.
- [`network_security_config.xml`](padifeni_android_app/app/src/main/res/xml/network_security_config.xml): habilita tráfico HTTP en claro (`cleartextTrafficPermitted="true"`) para `10.0.2.2` (emulador local) y `api.padifeni.app` (incluyendo subdominios).

---

## Estructura del proyecto

```text
padifeni_android_app/
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── gradle/libs.versions.toml
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/padifeni_android/
        │   │   ├── MainActivity.kt
        │   │   ├── data/
        │   │   │   ├── datasource/AuthLocalDataSource.kt
        │   │   │   ├── game/GameMultimodalRoundMapper.kt
        │   │   │   ├── local/
        │   │   │   │   ├── AprendeCacheManager.kt
        │   │   │   │   ├── LocalAudioPlayer.kt
        │   │   │   │   ├── LocalMediaRepository.kt
        │   │   │   │   ├── PerfilCacheManager.kt
        │   │   │   │   └── TiendaCacheManager.kt
        │   │   │   ├── remote/
        │   │   │   │   ├── AuthInterceptor.kt
        │   │   │   │   ├── RetroFitClient.kt
        │   │   │   │   ├── SessionManager.kt
        │   │   │   │   ├── SupabaseClientInstance.kt
        │   │   │   │   ├── ZentemiApiService.kt
        │   │   │   │   └── game/
        │   │   │   │       ├── GameWebSocketCliente.kt
        │   │   │   │       └── GameWebSocketModels.kt
        │   │   │   └── repository/
        │   │   │       ├── AprendeRepositoryImpl.kt
        │   │   │       ├── PartidaRepositoryImpl.kt
        │   │   │       ├── PerfilRepositoryImpl.kt
        │   │   │       └── TiendaRepositoryImpl.kt
        │   │   ├── domain/
        │   │   │   ├── model/
        │   │   │   │   ├── AprendeItem.kt
        │   │   │   │   ├── CriteriosPartida.kt
        │   │   │   │   ├── GameEnums.kt
        │   │   │   │   ├── PartidaModelos.kt
        │   │   │   │   ├── PerfilUser.kt
        │   │   │   │   └── TiendaItem.kt
        │   │   │   ├── repository/
        │   │   │   │   ├── AprendeRepository.kt
        │   │   │   │   ├── PartidaRepository.kt
        │   │   │   │   ├── PerfilRepository.kt
        │   │   │   │   └── TiendaRepository.kt
        │   │   │   └── usecase/
        │   │   │       ├── GetAprendeFilterDataUseCase.kt
        │   │   │       ├── GetPerfilDataUseCase.kt
        │   │   │       └── GetTiendaItemsUseCase.kt
        │   │   ├── presentation/
        │   │   │   ├── view/
        │   │   │   │   ├── AprendeFiltroScreen.kt
        │   │   │   │   ├── AprendeScreen.kt
        │   │   │   │   ├── CreateAccountScreen.kt
        │   │   │   │   ├── JuegaScreen.kt
        │   │   │   │   ├── LoginAccountScreen.kt
        │   │   │   │   ├── MenuDrawer.kt
        │   │   │   │   ├── PartidaEnCurso.kt
        │   │   │   │   ├── PartidaTerminadaScreen.kt
        │   │   │   │   ├── PerfilScreen.kt
        │   │   │   │   ├── SalaEsperaScreen.kt
        │   │   │   │   └── TiendaScreen.kt
        │   │   │   └── viewmodel/
        │   │   │       ├── AprendeViewModel.kt
        │   │   │       ├── JuegaSessionViewModel.kt
        │   │   │       ├── LoginViewModel.kt
        │   │   │       ├── PerfilViewModel.kt
        │   │   │       ├── RegisterViewModel.kt
        │   │   │       └── TiendaViewModel.kt
        │   │   └── ui/theme/
        │   │       ├── Color.kt
        │   │       ├── Theme.kt
        │   │       └── Type.kt
        │   └── res/
        │       ├── drawable/     # 130 archivos (100 img_<uuid>, 4 fondos de carta, logos e íconos)
        │       ├── font/         # 14 fuentes de la familia Supreme (.otf / .ttf)
        │       ├── raw/          # 100 archivos audio_<uuid>.m4a
        │       ├── values/       # colors.xml, strings.xml, themes.xml
        │       └── xml/          # backup_rules.xml, data_extraction_rules.xml, network_security_config.xml
        ├── test/java/com/example/padifeni_android/
        │   ├── AprendeSectionMappingTest.kt
        │   └── ExampleUnitTest.kt
        └── androidTest/java/com/example/padifeni_android/
            └── ExampleInstrumentedTest.kt
```

---

## Inventario completo de componentes

### 1. Punto de entrada y tema

| Archivo | Símbolos principales | Responsabilidad |
| --- | --- | --- |
| [`MainActivity.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/MainActivity.kt) | `MainActivity` | Configura edge-to-edge, lee `isLoggedIn` al arrancar, instancia ViewModels mediante `ViewModelProvider.Factory` y define el `NavHost` completo. |
| [`Color.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/ui/theme/Color.kt) | `Purple80`, `PurpleGrey80`, `Pink80`, `Purple40`, `PurpleGrey40`, `Pink40` | Paleta base de Material 3. |
| [`Type.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/ui/theme/Type.kt) | `PadiFeniFont`, `Typography` | Tipografía que carga `R.font.supreme_variable`. |
| [`Theme.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/ui/theme/Theme.kt) | `PadiFeni_AndroidTheme`, `DarkColorScheme`, `LightColorScheme` | Tema Compose con soporte para Dynamic Color en Android 12+ (`Build.VERSION_CODES.S`). |

### 2. Capa de presentación (`presentation/`)

#### Pantallas y composables (`presentation/view/`)

| Archivo | Composables | Función |
| --- | --- | --- |
| [`LoginAccountScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/LoginAccountScreen.kt) | `IniciarSesionScreen` | Formulario de inicio de sesión con validación de correo/contraseña y toggle de visibilidad. |
| [`CreateAccountScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/CreateAccountScreen.kt) | `CrearCuentaScreen`, `PasswordRequirementRow` | Registro con nombre, correo, validación reactiva de contraseña (5 reglas) y botón de envío. |
| [`AprendeScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/AprendeScreen.kt) | `AprendeScreen`, `AprendeListItem`, `AprendeCard` | Catálogo de vocabulario agrupado por sección en modo Cuadrícula o Lista, con botón de audio y FAB de filtro. |
| [`AprendeFiltroScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/AprendeFiltroScreen.kt) | `AprendeFiltroScreen` | Selección múltiple de categorías (o `"Todo"`) y selector de visualización (`Cuadrícula` / `Lista`). |
| [`TiendaScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/TiendaScreen.kt) | `TiendaScreen`, `TiendaCard` | Muestra puntos disponibles, cuadrícula de 2 columnas con badges (`Equipado` / `Comprado`) y compra/equipación al pulsar. |
| [`PerfilScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/PerfilScreen.kt) | `PerfilScreen` | Muestra nombre/correo, antigüedad, puntuación total, monedas, diseño equipado y botón **Cerrar sesión**. |
| [`JuegaScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/JuegaScreen.kt) | `JuegaScreen` | Configuración para crear partida (dificultad + secciones) o ingresar un PIN de 6 caracteres para unirse. |
| [`SalaEsperaScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/SalaEsperaScreen.kt) | `SalaEsperaScreen` | Lobby previo a la partida: muestra PIN, conteo de jugadores, estado del socket y botón **Iniciar partida** para el host. |
| [`PartidaEnCurso.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/PartidaEnCurso.kt) | `PartidaEnCursoScreen`, `PreguntaCirculoUnificado`, `AbanicoCartasRespuesta` | Pantalla de juego activo: temporizador `MM:SS`, ronda `X/Y`, puntaje, pregunta circular multimodal y abanico animado de cartas. |
| [`PartidaTerminadaScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/PartidaTerminadaScreen.kt) | `PartidaTerminadaScreen` | Resumen final con puntuación propia, tabla de clasificación y botón **Volver a jugar**. |
| [`MenuDrawer.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/MenuDrawer.kt) | `MenuDrawer`, `MenuItem` | Menú lateral superpuesto compartido entre módulos con navegación global y cierre de sesión. |

#### ViewModels (`presentation/viewmodel/`)

| Archivo | Clase / Enum | Estado y responsabilidades |
| --- | --- | --- |
| [`LoginViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/LoginViewModel.kt) | `LoginViewModel` | Ejecuta `signInWith(Email)`, guarda JWT en `SessionManager`, sincroniza `bootstrapAccount()` y persiste `isLoggedIn`. |
| [`RegisterViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/RegisterViewModel.kt) | `RegisterViewModel` | Ejecuta `signUpWith(Email)` (con metadata `"name"`), obtiene sesión/JWT, llama a `bootstrapAccount()` y persiste sesión. |
| [`AprendeViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/AprendeViewModel.kt) | `AprendeViewModel`, `ViewType` (`GRID`, `LIST`) | Carga vocabulario (con reintento a los `600 ms`), filtra por categorías, alterna vista y limpia caché al cerrar sesión. |
| [`TiendaViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/TiendaViewModel.kt) | `TiendaViewModel` | Carga puntos y artículos (con reintentos a los `400 ms`), compra o equipa ítems y dispara `onTiendaUpdated()`. |
| [`PerfilViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/PerfilViewModel.kt) | `PerfilViewModel` | Obtiene `PerfilUser` (con reintento a los `600 ms`) y limpia caché/estado al cerrar sesión. |
| [`JuegaSessionViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/JuegaSessionViewModel.kt) | `JuegaSessionViewModel` | Orquesta todo el ciclo multijugador: creación/unión, WebSocket, temporizador por ronda, audio, mapeo multimodal y ranking final. |

### 3. Capa de dominio (`domain/`)

| Subpaquete | Archivo | Símbolos |
| --- | --- | --- |
| `model` | [`AprendeItem.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/model/AprendeItem.kt) | `AprendeItem`, `AprendeCategory` |
| `model` | [`CriteriosPartida.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/model/CriteriosPartida.kt) | `CriteriosPartida`, `OpcionesCreacionPartida` |
| `model` | [`GameEnums.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/model/GameEnums.kt) | `GameDifficulty`, `GameSection` |
| `model` | [`PartidaModelos.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/model/PartidaModelos.kt) | `ModalidadContenido`, `PreguntaActual`, `CartaOpcion`, `RankingPlayer`, `EstadoFlujoJuego`, `PartidaState` |
| `model` | [`PerfilUser.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/model/PerfilUser.kt) | `PerfilUser` |
| `model` | [`TiendaItem.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/model/TiendaItem.kt) | `TiendaItem` |
| `repository` | [`AprendeRepository.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/repository/AprendeRepository.kt) | `AprendeRepository` |
| `repository` | [`PartidaRepository.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/repository/PartidaRepository.kt) | `PartidaRepository` |
| `repository` | [`PerfilRepository.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/repository/PerfilRepository.kt) | `PerfilRepository` |
| `repository` | [`TiendaRepository.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/repository/TiendaRepository.kt) | `TiendaRepository` |
| `usecase` | [`GetAprendeFilterDataUseCase.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/usecase/GetAprendeFilterDataUseCase.kt) | `GetAprendeFilterDataUseCase` |
| `usecase` | [`GetPerfilDataUseCase.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/usecase/GetPerfilDataUseCase.kt) | `GetPerfilDataUseCase` |
| `usecase` | [`GetTiendaItemsUseCase.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/usecase/GetTiendaItemsUseCase.kt) | `GetTiendaDataUseCase` |

### 4. Capa de datos (`data/`)

| Subpaquete | Archivo | Símbolos | Responsabilidad |
| --- | --- | --- | --- |
| `datasource` | [`AuthLocalDataSource.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/datasource/AuthLocalDataSource.kt) | `AuthLocalDataSource` | Persiste `is_logged_in` en DataStore `"settings"`. |
| `game` | [`GameMultimodalRoundMapper.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/game/GameMultimodalRoundMapper.kt) | `GameMultimodalRoundMapper`, `GameCatalogEntry`, `GameDisplayMediaType`, `GameContentModality`, `MappedRoundQuestion`, `MappedRoundAnswer`, `MappedGameRound` | Resuelve entradas contra el catálogo local y asigna modalidades deterministas de pregunta y cartas. |
| `local` | [`LocalMediaRepository.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/LocalMediaRepository.kt) | `LocalMediaRepository` | Mapea UUID → `R.drawable.img_<uuid>` y `R.raw.audio_<uuid>`. |
| `local` | [`LocalAudioPlayer.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/LocalAudioPlayer.kt) | `LocalAudioPlayer` | Reproduce y alterna audio local con `MediaPlayer`, exponiendo `playingKey`. |
| `local` | [`AprendeCacheManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/AprendeCacheManager.kt) | `AprendeCacheManager` | Caché JSON `aprende_cache.json` (`SCHEMA_VERSION = 3`). |
| `local` | [`PerfilCacheManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/PerfilCacheManager.kt) | `PerfilCacheManager` | Caché JSON `perfil_cache.json`. |
| `local` | [`TiendaCacheManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/TiendaCacheManager.kt) | `TiendaCacheManager`, `TiendaCacheData` | Caché JSON `tienda_cache.json`. |
| `remote` | [`SupabaseClientInstance.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/SupabaseClientInstance.kt) | `SupabaseClientInstance` | Singleton de Supabase (`Auth` + `Postgrest`). |
| `remote` | [`SessionManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/SessionManager.kt) | `SessionManager` | Carga, refresca y entrega el JWT vigente de Supabase. |
| `remote` | [`AuthInterceptor.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/AuthInterceptor.kt) | `AuthInterceptor` | Interceptor OkHttp que añade `Authorization: Bearer` y `Accept: application/json`. |
| `remote` | [`RetroFitClient.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/RetroFitClient.kt) | `RetrofitClient` | Instancia de Retrofit + OkHttp apuntando a `https://api.padifeni.app/`. |
| `remote` | [`ZentemiApiService.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/ZentemiApiService.kt) | `ZentemiApiService`, `AccountDto`, `LearningItemDto`, `CreateGameSessionRequest`, `CreateGameSessionResponse`, `StoreItemDto`, `InventoryActionDto` | Contrato REST y DTOs del backend Go. |
| `remote/game` | [`GameWebSocketCliente.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/game/GameWebSocketCliente.kt) | `GameWebSocketClient` | Cliente OkHttp WebSocket con autenticación Bearer, ping cada 20 s y emisión en `SharedFlow<GameSocketEvent>`. |
| `remote/game` | [`GameWebSocketModels.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/game/GameWebSocketModels.kt) | `WSClientMessage`, `WSServerEnvelope`, `GameSocketEvent` y payloads `WS*` | Modelos de mensajes WebSocket cliente↔servidor y eventos sellados. |
| `repository` | [`AprendeRepositoryImpl.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/repository/AprendeRepositoryImpl.kt) | `AprendeRepositoryImpl` | Vocabulario con caché, categorías estáticas y mapeo de `content_section`. |
| `repository` | [`PartidaRepositoryImpl.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/repository/PartidaRepositoryImpl.kt) | `PartidaRepositoryImpl` | Opciones de creación de partida y `POST v1/gamesession/`. |
| `repository` | [`PerfilRepositoryImpl.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/repository/PerfilRepositoryImpl.kt) | `PerfilRepositoryImpl` | Obtiene `AccountDto`, resuelve ítem equipado desde `TiendaRepository` y cachea perfil. |
| `repository` | [`TiendaRepositoryImpl.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/repository/TiendaRepositoryImpl.kt) | `TiendaRepositoryImpl` | Catálogo de tienda, saldo, compras, equipación y resolución de drawable equipado (`getEquippedCardDrawableRes`). |

### 5. Recursos empaquetados (`app/src/main/res/`)

- **`drawable/` (`130` archivos)**: `100` imágenes de vocabulario (`img_<uuid>`), `4` diseños de cartas (`morado.png`, `rosa.png`, `verde.png`, `azul_fuerte.png`), variantes de logo (`ic_logo.png`, `ic_logo_w.png`, `ic_logo_name.png`, `ic_logo_name_w.png`), `learn_icon.png` e íconos vectoriales XML (`sort`, `sound`, `tune`, `ic_book`, `ic_control`, `ic_tienda`, `ic_profile`, `ic_logout`, `ic_back`, `visibility_on`, `visibility_off`, etc.).
- **`raw/` (`100` archivos)**: pistas de pronunciación `audio_<uuid>.m4a`.
- **`font/` (`14` archivos)**: familia tipográfica `Supreme` (`supreme_variable.ttf`, `supreme_variableitalic.ttf` y 12 pesos/estilos `.otf`).

---

## Arquitectura y flujo de datos

La aplicación sigue una arquitectura en tres capas (**Presentation**, **Domain**, **Data**) con inyección de dependencias manual mediante `ViewModelProvider.Factory` dentro de [`MainActivity.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/MainActivity.kt):

```mermaid
flowchart LR
    UI["Presentation (Compose Screens + ViewModels)"] --> UC["Domain (UseCases + Repository Interfaces + Models)"]
    UC --> REPO["Data Repositories (Aprende, Tienda, Perfil, Partida)"]
    REPO --> NET["Remote (Retrofit + Supabase + WebSocket)"]
    REPO --> CACHE["Local (CacheManagers JSON + DataStore + LocalMediaRepository)"]
    UI --> GAME["JuegaSessionViewModel"]
    GAME --> MAPPER["GameMultimodalRoundMapper + LocalAudioPlayer"]
    GAME --> WS["GameWebSocketClient"]
```

- **`aprendeViewModel`**, **`perfilViewModel`** y **`tiendaViewModel`** tienen alcance de `MainActivity` para conservar estado entre pantallas del menú lateral.
- **`JuegaSessionViewModel`** tiene alcance del subgrafo de navegación `"juega_flow"`, compartiendo la misma instancia entre la pantalla de configuración, la sala de espera, la partida en curso y la pantalla de resultados.

---

## Navegación y ciclo de sesión

Al iniciar [`MainActivity.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/MainActivity.kt), se consulta de forma síncrona (`runBlocking`) el flag `is_logged_in` en [`AuthLocalDataSource.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/datasource/AuthLocalDataSource.kt) para elegir el destino inicial (`"aprende"` si está autenticado, `"inicio"` si no).

```mermaid
flowchart TD
    START(["Inicio App"]) --> CHECK{"is_logged_in == true?"}
    CHECK -- No --> INICIO["inicio (IniciarSesionScreen)"]
    CHECK -- Sí --> APRENDE["aprende (AprendeScreen)"]
    INICIO --> CREAR["crear_cuenta (CrearCuentaScreen)"]
    CREAR --> INICIO
    INICIO -- Login OK --> APRENDE
    CREAR -- Registro OK --> APRENDE

    APRENDE --> FILTRO["aprende_filtro (AprendeFiltroScreen)"]
    APRENDE <--> DRAWER["MenuDrawer (Navegación global)"]
    DRAWER --> TIENDA["tienda (TiendaScreen)"]
    DRAWER --> PERFIL["perfil (PerfilScreen)"]
    DRAWER --> JUEGA_FLOW

    subgraph JUEGA_FLOW ["Subgrafo: juega_flow (JuegaSessionViewModel compartido)"]
        JUEGA["juega (JuegaScreen)"] --> SALA["sala_espera (SalaEsperaScreen)"]
        SALA -- "flujo == EN_CURSO" --> CURSO["partida_en_curso (PartidaEnCursoScreen)"]
        CURSO -- "flujo == TERMINADA" --> FIN["partida_terminada (PartidaTerminadaScreen)"]
        FIN -- Volver a jugar --> JUEGA
    end
```

### Menú lateral (`MenuDrawer`)

Implementado en [`MenuDrawer.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/MenuDrawer.kt):
- Presenta los accesos a **Aprende**, **Juega**, **Tienda** y **Mi Perfil**.
- Acepta un callback `onBeforeNavigate` (utilizado en `SalaEsperaScreen` y `PartidaEnCursoScreen` para invocar `juegaSessionViewModel.salirDePartida()`, deteniendo audio/temporizador y cerrando el WebSocket antes de navegar).
- Incluye un botón **Cerrar sesión** que cierra la sesión en Supabase, limpia `SessionManager`, pone `is_logged_in = false` y limpia el back stack hacia `"inicio"`. En [`PerfilScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/PerfilScreen.kt), el botón dedicado de cierre de sesión también invoca `onSessionLoggedOut()` en `AprendeViewModel`, `PerfilViewModel` y `TiendaViewModel` para borrar sus cachés locales.

---

## Autenticación y capa de red

### 1. Inicio de sesión y registro

- **Inicio de sesión** ([`LoginAccountScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/LoginAccountScreen.kt), [`LoginViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/LoginViewModel.kt)):
  1. Valida localmente que el correo no esté vacío y cumpla `android.util.Patterns.EMAIL_ADDRESS`, y que la contraseña no esté vacía.
  2. Autentica contra Supabase Auth con `signInWith(Email)`.
  3. Extrae `session.accessToken`, lo guarda en [`SessionManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/SessionManager.kt) y ejecuta `POST v1/account/bootstrap` en el backend Go.
  4. Persiste `is_logged_in = true`, fuerza la recarga de `aprendeViewModel`, `perfilViewModel` y `tiendaViewModel`, y navega a `"aprende"`.

- **Registro** ([`CreateAccountScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/CreateAccountScreen.kt), [`RegisterViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/RegisterViewModel.kt)):
  1. Valida nombre, correo y requisitos reactivos de contraseña en pantalla: mínimo 8 caracteres, al menos 1 mayúscula, 1 minúscula, 1 dígito y 1 símbolo.
  2. Ejecuta `signUpWith(Email)` enviando `"name"` en la metadata del usuario; si Supabase no retorna sesión inmediata, realiza `signInWith(Email)`.
  3. Guarda el JWT en `SessionManager`, llama a `POST v1/account/bootstrap`, marca `is_logged_in = true`, recarga los módulos principales y navega a `"aprende"`.

### 2. Token JWT e interceptor HTTP

- [`SessionManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/SessionManager.kt): en cada llamada a `getToken()`, intenta cargar la sesión almacenada de Supabase (`loadFromStorage()`), refrescarla (`refreshCurrentSession()`) y retornar el `accessToken` vigente, usando `cachedToken` como respaldo en memoria.
- [`AuthInterceptor.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/AuthInterceptor.kt): adjunta `Authorization: Bearer <token>` (si existe) y `Accept: application/json` en todas las solicitudes de Retrofit.
- [`RetroFitClient.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/RetroFitClient.kt): configurado con `BASE_URL = "https://api.padifeni.app/"`, timeouts de conexión y lectura de 30 segundos y `HttpLoggingInterceptor` en nivel `BODY`.

### 3. Endpoints REST (`ZentemiApiService`)

Definidos en [`ZentemiApiService.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/ZentemiApiService.kt):

| Método | Ruta | Uso | DTO de respuesta |
| --- | --- | --- | --- |
| `GET` | `health` | Verificación de salud del backend | `Map<String, String>` |
| `GET` | `v1/account` | Perfil, puntaje total, monedas y fecha de creación | `AccountDto` |
| `POST` | `v1/account/bootstrap` | Inicialización/sincronización de cuenta tras login/registro | `AccountDto` |
| `GET` | `v1/learning/` | Descarga completa del vocabulario español–yühmu | `List<LearningItemDto>` |
| `GET` | `v1/learning/sections` | Consulta filtrada por `sections` (query param) | `List<LearningItemDto>` |
| `POST` | `v1/gamesession/` | Crea sesión de juego con `host_id`, `difficulty` y `selected_sections` | `CreateGameSessionResponse` |
| `GET` | `v1/inventory` | Lista de artículos adquiridos por el usuario | `List<InventoryActionDto>` |
| `GET` | `v1/store` | Catálogo completo de tienda con flags `owned` e `is_equipped` | `List<StoreItemDto>` |
| `POST` | `v1/store/{itemID}/purchase` | Compra un artículo de la tienda | `InventoryActionDto` |
| `PUT` | `v1/inventory/{itemID}/equip` | Equipa un artículo del inventario | `InventoryActionDto` |

---

## Gestión de recursos multimedia locales y caché

### Recursos empaquetados (`LocalMediaRepository`)

[`LocalMediaRepository.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/LocalMediaRepository.kt) resuelve los recursos estáticos incluidos en el APK a partir del UUID de cada término:
- Normaliza el UUID con `UUID.fromString(uuid).toString().replace("-", "_")`.
- **Imágenes**: busca `img_<uuid_normalizado>` en `res/drawable/` (`100` recursos `img_*` empaquetados; si no existe, `Aprende` usa `R.drawable.ic_logo`).
- **Audios**: busca `audio_<uuid_normalizado>` en `res/raw/` (`100` archivos `.m4a` empaquetados).
- **Fondos de cartas de tienda**: `morado.png`, `rosa.png`, `verde.png` y `azul_fuerte.png` en `res/drawable/`.

### Reproductor de audio (`LocalAudioPlayer`)

[`LocalAudioPlayer.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/LocalAudioPlayer.kt) encapsula `android.media.MediaPlayer` y expone `playingKey: StateFlow<String?>`:
- Soporta reproducción directa (`playUuid`, `playResId`) y alternancia play/stop (`toggleByUuid`, `toggleByResId`).
- Libera el `MediaPlayer` activo antes de iniciar una nueva pista y al finalizar la reproducción (`OnCompletionListener`).
- En `AprendeScreen` se libera automáticamente mediante `DisposableEffect`, y en `JuegaSessionViewModel` al enviar respuesta, al cambiar de ronda, al terminar/salir de la partida y en `onCleared()`.

### Estrategia de caché offline-first

| Gestor | Archivo en `context.filesDir` | Datos guardados | Comportamiento |
| --- | --- | --- | --- |
| [`AprendeCacheManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/AprendeCacheManager.kt) | `aprende_cache.json` (`SCHEMA_VERSION = 3`) | `id`, `title`, `subtitle`, `category`, `contentSection` | Lee caché primero si `!forceRefresh`; resuelve `imageRes` y `audioRes` en tiempo de carga; respaldo si falla la red. |
| [`PerfilCacheManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/PerfilCacheManager.kt) | `perfil_cache.json` | `nombre`, `miembroDesde`, `puntajeTotal`, `monedas`, `articuloEquipado` | Lee caché primero si `!forceRefresh`; respaldo ante errores de red. |
| [`TiendaCacheManager.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/local/TiendaCacheManager.kt) | `tienda_cache.json` | `puntos` y lista de `TiendaItem` | Lee caché primero si `!forceRefresh`; se actualiza tras consultar saldo/catálogo, comprar o equipar ítems. |

---

## Módulos funcionales

### 1. Aprende (Vocabulario y Filtros)

- **Archivos principales**: [`AprendeScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/AprendeScreen.kt), [`AprendeFiltroScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/AprendeFiltroScreen.kt), [`AprendeViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/AprendeViewModel.kt), [`AprendeRepositoryImpl.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/repository/AprendeRepositoryImpl.kt).
- **Funcionamiento**:
  - Descarga el vocabulario completo de `GET v1/learning/` (con un reintento automático tras `600 ms` en `AprendeViewModel`).
  - Agrupa los elementos por secciones usando `mapSectionToCategory`:

| `content_section` (Backend) | Categoría UI |
| --- | --- |
| `food`, `fruits_vegetables_plants` | `Alimentos` |
| `animals` | `Animales` |
| `kinship` | `Familia` |
| `adjectives_colors` | `Adjetivos/Colores` |
| `numbers` | `Números` |
| `objects` (y fallback por defecto) | `Objetos` |
| `body` | `Cuerpo` |
| `weather` | `Clima` |

  - Permite alternar entre **Cuadrícula** (`ViewType.GRID` con `AprendeCard`: imagen, botón de audio, título en yühmu y subtítulo en español) y **Lista** (`ViewType.LIST` con `AprendeListItem` compacto sin imágenes), además de filtrar múltiples categorías o `"todo"` desde `AprendeFiltroScreen` accesible mediante el FAB.

### 2. Tienda e Inventario

- **Archivos principales**: [`TiendaScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/TiendaScreen.kt), [`TiendaViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/TiendaViewModel.kt), [`TiendaRepositoryImpl.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/repository/TiendaRepositoryImpl.kt).
- **Funcionamiento**:
  - Muestra el saldo actual (`coins` de `v1/account`) y una cuadrícula de 2 columnas con los diseños de cartas de `GET v1/store`.
  - Mapea el campo `asset` (eliminando la extensión en minúsculas) a su drawable local (`morado`, `rosa`, `verde`, `azul_fuerte`; fallback `ic_logo`).
  - Al pulsar una tarjeta:
    - Si `!item.owned`: ejecuta `POST v1/store/{itemID}/purchase`, recarga tienda y saldo desde el servidor y notifica a `PerfilViewModel`.
    - Si `item.owned`: ejecuta `PUT v1/inventory/{itemID}/equip`, marca la carta como equipada (`Equipado`) y notifica a `PerfilViewModel`.
  - El diseño equipado es consultado por `JuegaSessionViewModel` (`getEquippedCardDrawableRes`) para vestir las cartas del abanico de respuestas en las partidas (por defecto usa `R.drawable.morado`).

### 3. Mi Perfil

- **Archivos principales**: [`PerfilScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/PerfilScreen.kt), [`PerfilViewModel.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/viewmodel/PerfilViewModel.kt), [`PerfilRepositoryImpl.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/repository/PerfilRepositoryImpl.kt).
- **Funcionamiento**:
  - Obtiene `AccountDto` desde `GET v1/account` y el nombre del ítem equipado desde `TiendaRepository.getEquippedItemName()`.
  - Muestra nombre (o correo si `name` es nulo), fecha de registro (`createdAt.take(10)`), `Puntuación total`, `Monedas`, `Artículo equipado` y botón de **Cerrar sesión**.

### 4. Juega (Multijugador en Tiempo Real)

#### A. Configuración de partida (`JuegaScreen`)

- **Archivos**: [`JuegaScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/JuegaScreen.kt), [`GameEnums.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/domain/model/GameEnums.kt), [`PartidaRepositoryImpl.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/repository/PartidaRepositoryImpl.kt).
- **Crear partida (Host)**:
  - Selección única de dificultad (`GameDifficulty`):
    - **Fácil** (`easy`) · `20` rondas
    - **Medio** (`medium`) · `30` rondas
    - **Difícil** (`hard`) · `40` rondas
    - **Extremo** (`extreme`) · `50` rondas
  - Selección múltiple de secciones (`GameSection`), exigiendo al menos una categoría seleccionada. Si elige `"Todas"`, envía los 9 slugs activos (`food`, `fruits_vegetables_plants`, `animals`, `kinship`, `adjectives_colors`, `numbers`, `objects`, `body`, `weather`).
  - Llama a `POST v1/gamesession/`, obtiene `session_id` y `join_code`, conecta el WebSocket como host y navega a `sala_espera`.
- **Unirse a partida (Invitado)**:
  - Entrada de código PIN de 6 caracteres filtrada al alfabeto `ABCDEFGHJKLMNPQRSTUVWXYZ23456789` (excluye caracteres ambiguos como `0`, `O`, `1`, `I`).
  - Conecta el WebSocket con el `join_code` ingresado y navega a `sala_espera`.

#### B. Protocolo WebSocket (`GameWebSocketClient`)

Implementado en [`GameWebSocketCliente.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/game/GameWebSocketCliente.kt) y [`GameWebSocketModels.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/remote/game/GameWebSocketModels.kt):

- **URL**: `wss://api.padifeni.app/v1/gamesession/ws?join_code=<PIN>&player_id=<ID>`
- **Autenticación y Keep-Alive**: refresca el JWT de Supabase, envía `Authorization: Bearer <token>`, ping cada 20 segundos y traduce códigos HTTP de fallo (`400`, `401`, `403`, `404`, `5xx`).
- **Mensajes Cliente → Servidor (`WSClientMessage`)**:
  - `start_game`: enviado por el host desde la sala de espera.
  - `submit_answer`: envía `{ "answer_id": "<id>" }` al seleccionar una carta.
- **Eventos Servidor → Cliente (`GameSocketEvent`)**:
  - `connected`: confirma estado inicial (`waiting`, `in_progress`, `finished`) y `join_code`.
  - `player_joined` / `player_disconnected`: actualiza el contador de jugadores conectados en la sala.
  - `game_started` / `round_started`: inicia la partida o avanza a una nueva ronda con pregunta, opciones y timestamps (`server_now`, `round_ends_at`).
  - `answer_result`: entrega si la respuesta fue correcta, puntos ganados y puntaje total acumulado.
  - `state_sync`: sincroniza ronda actual, pregunta, opciones, `already_answered`, `total_score` y temporizador en reconexiones.
  - `game_ended`: entrega `game_duration_ms` y `leaderboard` final.
  - `error`: propaga mensajes de error estructurados desde el servidor.

#### C. Sala de espera, Partida en curso y Resultados

1. **Sala de espera** ([`SalaEsperaScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/SalaEsperaScreen.kt)):
   - Muestra el PIN de la sala, el número de jugadores conectados y el estado de conexión.
   - Si es anfitrión (`esHost == true`), habilita el botón **Iniciar partida** cuando `estadoConexion == "connected"`.
   - En cuanto el WebSocket cambia `flujo` a `EstadoFlujoJuego.EN_CURSO`, navega automáticamente a `partida_en_curso`.
2. **Partida en curso** ([`PartidaEnCurso.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/PartidaEnCurso.kt)):
   - **Cabecera de estado**: reloj descendente `MM:SS` calculado con `Duration.between(Instant.parse(serverNow), Instant.parse(roundEndsAt))`, indicador `Ronda X/Y`, tarjeta de puntaje del usuario y chip `"Respuesta enviada"` al bloquear la ronda.
   - **Pregunta central (`PreguntaCirculoUnificado`)**: círculo de `216.dp` que muestra:
     - `AUDIO`: botón interactivo con reproducción automática al iniciar la ronda y control táctil para reproducir/detener.
     - `IMAGE`: imagen local circular (con fallback a texto si no hay recurso).
     - `TEXT`: palabra en español o yühmu.
   - **Abanico de respuestas (`AbanicoCartasRespuesta`)**: muestra las cartas en abanico con rotaciones y desplazamientos animados (`animateFloatAsState`), usando de fondo el diseño equipado en Tienda (`R.drawable.morado` por defecto). Al elegir una carta se bloquean las demás, se envía `submit_answer` y se resalta el borde según el resultado (`#10B981` verde si es correcto, `#EF4444` rojo si es incorrecto).
3. **Partida terminada** ([`PartidaTerminadaScreen.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/presentation/view/PartidaTerminadaScreen.kt)):
   - Muestra la puntuación final del jugador y la tabla de clasificación ordenada por puntaje descendente.
   - El botón **Volver a jugar** (y el botón atrás del sistema) ejecuta `salirDePartida()`, limpia el estado de partida y regresa a `juega` conservando las preferencias de dificultad y secciones.

---

## Motor multimodal de rondas

Implementado en [`GameMultimodalRoundMapper.kt`](padifeni_android_app/app/src/main/java/com/example/padifeni_android/data/game/GameMultimodalRoundMapper.kt), enriquece las rondas recibidas por WebSocket con los recursos locales del catálogo de `Aprende`:

1. **Resolución de entradas**: busca cada pregunta y opción en el catálogo por UUID; si no coincide, normaliza el texto (minúsculas, descomposición NFD sin acentos/diacríticos) comparando contra `yuhmu` y `spanish`, desambiguando duplicados según sección compartida (`+10` puntos) y disponibilidad local de imagen (`+3`) y audio (`+2`).
2. **Aleatoriedad determinista**: utiliza un generador propio (`SeededRandom` con hash FNV-1a 64-bit sobre `"$sessionId:$roundNumber"`), garantizando resultados reproducibles por sesión y ronda.
3. **Selección de modalidad de pregunta (`pickQuestionModality`)**:
   - Si el backend indica `"audio"` y existe audio local, usa `AUDIO`.
   - Si indica `"image"` y existe imagen local, usa `IMAGE`.
   - Si indica `"text"`, sortea entre `TEXT_YUHMU` (peso `2`) y `TEXT_SPANISH` (peso `2`).
   - En cualquier otro caso o si falta el recurso sugerido, sortea del pool ponderado disponible: `AUDIO` (`3`), `IMAGE` (`3`), `TEXT_SPANISH` (`1`), `TEXT_YUHMU` (`1`).
4. **Contrato de modalidades en cartas de respuesta (`allowedAnswerModalitiesFor` y `pickAnswerModality`)**:
   - **Nunca** se asigna `AUDIO` a las cartas de respuesta (reforzado tanto en `GameMultimodalRoundMapper` como en `JuegaSessionViewModel.toCartaOpcion`).
   - Cada modalidad de pregunta restringe las modalidades permitidas para sus cartas:
     - `IMAGE` → `TEXT_YUHMU`
     - `TEXT_YUHMU` → `TEXT_SPANISH`, `IMAGE`
     - `TEXT_SPANISH` → `TEXT_YUHMU`
     - `AUDIO` → `IMAGE`, `TEXT_SPANISH`, `TEXT_YUHMU`
   - Si la respuesta del backend viene marcada como `"image"`, `IMAGE` está permitido y existe imagen local, tiene un **75%** de probabilidad (`rng.nextInt(100) < 75`) de mostrarse como imagen; en caso contrario prioriza modalidades aún no usadas en la ronda.
   - `safeTextOrFallback` evita mostrar UUIDs crudos en pantalla si faltara algún recurso gráfico.

---

## Pruebas y ejecución

### Tests incluidos

- [`AprendeSectionMappingTest.kt`](padifeni_android_app/app/src/test/java/com/example/padifeni_android/AprendeSectionMappingTest.kt): valida el mapeo de secciones del backend a categorías UI (`animals` → `Animales`, `food` + `fruits_vegetables_plants` → `Alimentos`), los slugs activos de `GameSection.toBackendSlugs("Todas")` y la exclusión de secciones retiradas (`clothing_accessories`, `articles`, `verbs`, `greetings`).
- [`ExampleUnitTest.kt`](padifeni_android_app/app/src/test/java/com/example/padifeni_android/ExampleUnitTest.kt) y [`ExampleInstrumentedTest.kt`](padifeni_android_app/app/src/androidTest/java/com/example/padifeni_android/ExampleInstrumentedTest.kt): plantillas base de pruebas unitarias e instrumentadas.

### Comandos desde `padifeni_android_app/`

En Windows (PowerShell o CMD):

```powershell
cd padifeni_android_app
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

En Linux / macOS:

```bash
cd padifeni_android_app
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

> [!TIP]
> Para abrir el proyecto en Android Studio, selecciona directamente la carpeta [`padifeni_android_app/`](padifeni_android_app/) (donde reside `settings.gradle.kts` y el wrapper de Gradle) y asegúrate de tener configurado el SDK de Android en `local.properties`.