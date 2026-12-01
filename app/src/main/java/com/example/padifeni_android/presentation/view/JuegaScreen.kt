package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.padifeni_android.R
import com.example.padifeni_android.presentation.viewmodel.JuegaSessionViewModel
import java.util.Locale

private const val ALLOWED_PIN_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

private fun roundsForDifficulty(difficulty: String): Int? = when (difficulty.trim().lowercase(Locale.ROOT)) {
    "easy", "fácil", "facil" -> 20
    "medium", "medio" -> 30
    "hard", "difícil", "dificil" -> 40
    "extreme", "extremo" -> 50
    else -> null
}

/**
 * Pantalla de entrada al modo multijugador Juega.
 * Permite crear una partida eligiendo dificultad y secciones temáticas, o unirse
 * a una sala existente mediante un código PIN de 6 caracteres sin ambigüedades.
 *
 * @param navController Controlador de navegación dentro de `juega_flow`.
 * @param viewModel ViewModel compartido de la sesión multijugador.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuegaScreen(
    navController: NavController,
    viewModel: JuegaSessionViewModel
) {
    val criterios = viewModel.criterios.value
    val opcionesBackend = viewModel.opcionesBackend.value
    val state = viewModel.state.value
    val errorSecciones = viewModel.errorSecciones.value

    var codigoJuego by remember { mutableStateOf("") }
    var codigoError by remember { mutableStateOf(false) }
    var isPinFocused by remember { mutableStateOf(false) }
    val isMenuOpen = remember { mutableStateOf(false) }
    val joinSectionBringIntoView = remember { BringIntoViewRequester() }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)

    LaunchedEffect(isPinFocused, imeBottom) {
        if (isPinFocused && imeBottom > 0) {
            joinSectionBringIntoView.bringIntoView()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F6FC))
    ) {
        Scaffold(
            containerColor = Color(0xFFF8F6FC),
            contentWindowInsets = ScaffoldDefaults.contentWindowInsets.union(WindowInsets.ime)
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 12.dp,
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { isMenuOpen.value = true }) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.sort),
                                        contentDescription = "Menú",
                                        tint = Color(0xFF4C18C9)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Juega",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFBFA8FF)
                                )
                            }
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_name),
                                contentDescription = "Logo",
                                modifier = Modifier
                                    .width(140.dp)
                                    .height(46.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                }

                if (state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF7C3AED))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))

                            if (!state.errorMensaje.isNullOrBlank()) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = state.errorMensaje,
                                            color = Color(0xFFB91C1C),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = { viewModel.limpiarError() }) {
                                            Text("Cerrar", color = Color(0xFFB91C1C), fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Crear partida",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4C18C9)
                            )
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Dificultad",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4C18C9)
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    opcionesBackend.dificultades.forEach { nivel ->
                                        val seleccionada = criterios.dificultad == nivel
                                        val rounds = roundsForDifficulty(nivel)
                                        val labelText = if (rounds != null) "$nivel · $rounds" else nivel
                                        JuegaFilterChip(
                                            text = labelText,
                                            selected = seleccionada,
                                            onClick = { viewModel.actualizarDificultad(nivel) }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Secciones (Selecciona al menos 1)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4C18C9)
                                    )
                                }

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    opcionesBackend.categorias.forEach { categoria ->
                                        val seleccionada = criterios.categoriasSeleccionadas.contains(categoria)
                                        JuegaFilterChip(
                                            text = categoria,
                                            selected = seleccionada,
                                            onClick = { viewModel.toggleCategoria(categoria) }
                                        )
                                    }
                                }

                                if (errorSecciones) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Debes seleccionar al menos una sección para continuar.",
                                        color = Color.Red,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = {
                                    viewModel.crearPartida {
                                        navController.navigate("sala_espera")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(55.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "Crear partida",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFDCD6EE))
                                Text(
                                    text = " o ",
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFDCD6EE))
                            }
                        }

                        item {
                            val pinLimpio = codigoJuego.trim()
                            val pinListo = pinLimpio.length == 6

                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .bringIntoViewRequester(joinSectionBringIntoView)
                                    .padding(bottom = 32.dp)
                            ) {
                                Text(
                                    text = "Unirse a una partida",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4C18C9)
                                )

                                OutlinedTextField(
                                    value = codigoJuego,
                                    onValueChange = { nuevoTexto ->
                                        val filtrado = nuevoTexto
                                            .uppercase(Locale.ROOT)
                                            .filter { it in ALLOWED_PIN_CHARS }
                                            .take(6)
                                        codigoJuego = filtrado
                                        if (filtrado.length == 6) codigoError = false
                                    },
                                    placeholder = {
                                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "ABC234",
                                                color = Color(0xFF9370DB).copy(alpha = 0.6f),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    isError = codigoError,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .onFocusChanged { isPinFocused = it.isFocused },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        disabledContainerColor = Color.White,
                                        errorContainerColor = Color.White,
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        errorBorderColor = Color.Red
                                    )
                                )

                                Button(
                                    onClick = {
                                        if (pinListo) {
                                            codigoError = false
                                            viewModel.unirseAPartida(pinLimpio) {
                                                navController.navigate("sala_espera")
                                            }
                                        } else {
                                            codigoError = true
                                        }
                                    },
                                    enabled = pinListo,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(55.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (pinListo) Color(0xFF7C3AED) else Color(0xFFB4A5EE),
                                        disabledContainerColor = Color(0xFFB4A5EE),
                                        contentColor = Color.White,
                                        disabledContentColor = Color.White.copy(alpha = 0.85f)
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = "Unirme",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isMenuOpen.value) {
        MenuDrawer(
            currentRoute = "juega",
            navController = navController,
            onDismiss = { isMenuOpen.value = false }
        )
    }
}

/** Chip de selección sin salto de línea interno para evitar cortes de palabra en filas ajustables. */
@Composable
private fun JuegaFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = text,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF7C3AED),
            selectedLabelColor = Color.White,
            containerColor = Color.White,
            labelColor = Color(0xFF4C18C9)
        ),
        shape = RoundedCornerShape(20.dp)
    )
}