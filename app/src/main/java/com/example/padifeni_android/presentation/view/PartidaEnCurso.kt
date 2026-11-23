package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.example.padifeni_android.presentation.viewmodel.PartidaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartidaEnCursoScreen(
    navController: NavController,
    pinSala: String,
    viewModel: PartidaViewModel
) {
    val state = viewModel.state.value
    val feedback = viewModel.feedbackMensaje.value
    val isMenuOpen = remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F6FC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. BARRA SUPERIOR
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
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
                            .width(130.dp)
                            .height(40.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. CONTENIDO PRINCIPAL DE LA PARTIDA
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        // Tiempo restante dinámico
                        Column {
                            Text(text = "Tiempo restante", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                text = state.tiempoRestante,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0D9488)
                            )
                        }

                        // Columna derecha: Tu tarjeta + Ranking de otros jugadores
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(Color(0xFF7C3AED), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_profile),
                                            contentDescription = "Avatar",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(text = "Tu", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF4C18C9))
                                        Text(text = "${state.tusPuntos} puntos", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }

                            state.ranking.forEach { player ->
                                PuestoRankingItem(
                                    puesto = player.puesto.toString(),
                                    nombre = player.nombre,
                                    puntos = "${player.puntos} puntos",
                                    colorPuesto = Color(0xFF0D9488)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (feedback != null) {
                        Text(
                            text = feedback,
                            color = Color(0xFF7C3AED),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Círculo central con signo de interrogación
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .background(Color(0xFFC4B5FD), CircleShape)
                            .clickable { viewModel.reproducirAudio() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "?",
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Disparador temporal para probar la pantalla final antes de conectar el temporizador real
                    TextButton(
                        onClick = { navController.navigate("partida_terminada") }
                    ) {
                        Text(
                            text = "Ver resultados (simular fin)",
                            color = Color(0xFF6D28D9),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // 3. TARJETAS INFERIORES DINÁMICAS (Opciones de respuesta)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .offset(y = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom
                ) {
                    state.opcionesCartas.forEachIndexed { index, carta ->
                        val offsetValue = when (index) {
                            0 -> 15.dp
                            2 -> (-15).dp
                            else -> 0.dp
                        }

                        Card(
                            modifier = Modifier
                                .width(if (index == 0) 110.dp else 120.dp)
                                .height(if (index == 0) 180.dp else 190.dp)
                                .offset(x = offsetValue)
                                .clickable { viewModel.seleccionarCarta(carta.id) },
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = when (index) {
                                    0 -> Color(0xFF1E1B4B)
                                    1 -> Color(0xFF130F30)
                                    else -> Color(0xFF0F0C29)
                                }
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (carta.imageRes != null) {
                                    Image(
                                        painter = painterResource(id = carta.imageRes!!),
                                        contentDescription = carta.texto,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = carta.texto,
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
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
}

@Composable
fun PuestoRankingItem(puesto: String, nombre: String, puntos: String, colorPuesto: Color) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(150.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(colorPuesto, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = puesto, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = nombre, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF4C18C9))
                    Text(text = puntos, fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}