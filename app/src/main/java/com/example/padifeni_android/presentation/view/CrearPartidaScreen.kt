package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.padifeni_android.R
import com.example.padifeni_android.presentation.viewmodel.CrearPartidaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearPartidaScreen(
    navController: NavController,
    viewModel: CrearPartidaViewModel
) {
    val criterios = viewModel.criterios.value

    // Estado para saber cuál opción está expandida inline actualmente (ej: "jugadores", "categoria", etc.)
    var seccionExpandida by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F6FC))
    ) {
        Scaffold(
            containerColor = Color(0xFFF8F6FC)
        ) { paddingValues ->
            Column(
                modifier = Modifier.fillMaxSize()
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
                                TextButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_back),
                                        contentDescription = "Regresar",
                                        tint = Color(0xFF4C18C9),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Regresar",
                                        color = Color(0xFF4C18C9),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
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
                        Spacer(modifier = Modifier.height(4.dp))

                    }
                }


                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "¡Personaliza tu partida!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4C18C9),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )

                // 2. TARJETA FLOTANTE CON LOS FILTROS
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 8.dp)
                    ) {
                        item {
                            FiltroItemRow(
                                iconRes = R.drawable.ic_star,
                                titulo = "Partida predeterminada",
                                tieneCheckOStar = true,
                                checkedState = criterios.partidaPredeterminada,
                                onCheckedChange = { viewModel.actualizarPredeterminada(it) },
                                onClick = { viewModel.actualizarPredeterminada(!criterios.partidaPredeterminada) }
                            )
                            HorizontalDivider(color = Color(0xFFE2D9F3), thickness = 1.dp)
                        }

                        item {
                            FiltroItemRow(
                                iconRes = R.drawable.ic_profile,
                                titulo = "Jugadores Máximos",
                                isExpanded = seccionExpandida == "jugadores",
                                onClick = {
                                    seccionExpandida = if (seccionExpandida == "jugadores") null else "jugadores"
                                }
                            )
                            // Si está expandido, mostramos el selector inline exactamente como en tu imagen
                            if (seccionExpandida == "jugadores") {
                                InlineSelectorBox(
                                    valorActual = criterios.jugadoresMaximos.toString(),
                                    opciones = listOf("2", "4", "6", "8"),
                                    onSeleccion = {
                                        viewModel.actualizarJugadores(it.toInt())
                                        seccionExpandida = null
                                    }
                                )
                            }
                            HorizontalDivider(color = Color(0xFFE2D9F3), thickness = 1.dp)
                        }

                        item {
                            FiltroItemRow(
                                iconRes = R.drawable.ic_book,
                                titulo = "Categoría",
                                isExpanded = seccionExpandida == "categoria",
                                onClick = {
                                    seccionExpandida = if (seccionExpandida == "categoria") null else "categoria"
                                }
                            )
                            if (seccionExpandida == "categoria") {
                                InlineSelectorBox(
                                    valorActual = criterios.categoria,
                                    opciones = listOf("General", "Cultura", "Ciencia", "Entretenimiento"),
                                    onSeleccion = {
                                        viewModel.actualizarCategoria(it)
                                        seccionExpandida = null
                                    }
                                )
                            }
                            HorizontalDivider(color = Color(0xFFE2D9F3), thickness = 1.dp)
                        }

                        item {
                            FiltroItemRow(
                                iconRes = R.drawable.ic_control,
                                titulo = "Dificultad",
                                isExpanded = seccionExpandida == "dificultad",
                                onClick = {
                                    seccionExpandida = if (seccionExpandida == "dificultad") null else "dificultad"
                                }
                            )
                            if (seccionExpandida == "dificultad") {
                                InlineSelectorBox(
                                    valorActual = criterios.dificultad,
                                    opciones = listOf("Fácil", "Media", "Difícil"),
                                    onSeleccion = {
                                        viewModel.actualizarDificultad(it)
                                        seccionExpandida = null
                                    }
                                )
                            }
                            HorizontalDivider(color = Color(0xFFE2D9F3), thickness = 1.dp)
                        }

                        item {
                            FiltroItemRow(
                                iconRes = R.drawable.ic_clock,
                                titulo = "Duración por ronda",
                                isExpanded = seccionExpandida == "duracion",
                                onClick = {
                                    seccionExpandida = if (seccionExpandida == "duracion") null else "duracion"
                                }
                            )
                            if (seccionExpandida == "duracion") {
                                InlineSelectorBox(
                                    valorActual = "${criterios.duracionPorRonda}s",
                                    opciones = listOf("15s", "30s", "45s", "60s"),
                                    onSeleccion = {
                                        viewModel.actualizarDuracionRonda(it.replace("s","").toInt())
                                        seccionExpandida = null
                                    }
                                )
                            }
                            HorizontalDivider(color = Color(0xFFE2D9F3), thickness = 1.dp)
                        }

                        item {
                            FiltroItemRow(
                                iconRes = R.drawable.ic_question,
                                titulo = "¿Permitir pistas?",
                                tieneCheckOStar = true,
                                checkedState = criterios.permitirPistas,
                                onCheckedChange = { viewModel.permitirPistas(it) },
                                onClick = { viewModel.permitirPistas(!criterios.permitirPistas) }
                            )
                            HorizontalDivider(color = Color(0xFFE2D9F3), thickness = 1.dp)
                        }

                        item {
                            FiltroItemRow(
                                iconRes = R.drawable.ic_lock,
                                titulo = "¿Es privada?",
                                tieneCheckOStar = true,
                                checkedState = criterios.esPrivada,
                                onCheckedChange = { viewModel.actualizarEsPrivada(it) },
                                onClick = { viewModel.actualizarEsPrivada(!criterios.esPrivada) }
                            )
                            HorizontalDivider(color = Color(0xFFE2D9F3), thickness = 1.dp)
                        }

                        item {
                            FiltroItemRow(
                                iconRes = R.drawable.ic_hashtag,
                                titulo = "Cantidad de rondas",
                                isExpanded = seccionExpandida == "rondas",
                                onClick = {
                                    seccionExpandida = if (seccionExpandida == "rondas") null else "rondas"
                                }
                            )
                            if (seccionExpandida == "rondas") {
                                InlineSelectorBox(
                                    valorActual = criterios.cantidadRondas.toString(),
                                    opciones = listOf("3", "5", "7", "10"),
                                    onSeleccion = {
                                        viewModel.actualizarCantidadRondas(it.toInt())
                                        seccionExpandida = null
                                    }
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    viewModel.crearPartidaEnBackend { pinSala ->
                                        // Al responder el backend de forma exitosa, navegamos a la pantalla de juego
                                        navController.navigate("partida_en_curso/$pinSala") {
                                            popUpTo("juega") { inclusive = false }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(55.dp)
                                    .padding(horizontal = 20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A29FF)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "Crear partida",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}

// Fila base de cada filtro
@Composable
fun FiltroItemRow(
    iconRes: Int,
    titulo: String,
    tieneCheckOStar: Boolean = false,
    checkedState: Boolean = false,
    isExpanded: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {},
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = titulo,
                tint = Color(0xFF7C3AED),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = titulo,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF4C18C9)
            )
        }

        if (tieneCheckOStar) {
            Checkbox(
                checked = checkedState,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF7C3AED))
            )
        } else {
            // Cambia el icono de la flecha dependiendo de si está expandido (arriba) o contraído (abajo)
            val flechaIcon = if (isExpanded) R.drawable.ic_arrow_up else R.drawable.ic_arrow_down
            Icon(
                painter = painterResource(id = flechaIcon),
                contentDescription = "Expandir",
                tint = Color(0xFF7C3AED),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// Componente visual de la cajita blanca desplegada con borde redondeado exactamente como en tu imagen
@Composable
fun InlineSelectorBox(
    valorActual: String,
    opciones: List<String>,
    onSeleccion: (String) -> Unit
) {
    var menuExpandido by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color.White, RoundedCornerShape(16.dp))
                .clickable { menuExpandido = true },
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Texto seleccionado centrado en color verde/agua como en tu diseño
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = valorActual,
                        color = Color(0xFF2DD4BF),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_down),
                    contentDescription = "Desplegar opciones",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Menú desplegable flotante adjunto a la cajita
            DropdownMenu(
                expanded = menuExpandido,
                onDismissRequest = { menuExpandido = false },
                modifier = Modifier.background(Color.White)
            ) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(text = opcion, color = Color(0xFF4C18C9), fontWeight = FontWeight.Medium) },
                        onClick = {
                            onSeleccion(opcion)
                            menuExpandido = false
                        }
                    )
                }
            }
        }
    }
}