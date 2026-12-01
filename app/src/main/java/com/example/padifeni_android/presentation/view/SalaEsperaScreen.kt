package com.example.padifeni_android.presentation.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.padifeni_android.R

/**
 * Lobby de sala de espera previo al inicio de una partida multijugador.
 * Muestra el PIN de la sala, jugadores conectados, estado WebSocket y el botón
 * para iniciar la partida cuando el usuario es el anfitrión.
 *
 * @param navController Controlador de navegación.
 * @param pinSala Código de 6 caracteres para compartir con otros jugadores.
 * @param esHost Indica si el usuario actual creó la sala.
 * @param jugadoresConectados Número de participantes conectados en tiempo real.
 * @param estadoConexion Estado textual del socket (`"Conectando..."`, `"connected"`, `"Desconectado"`).
 * @param errorMensaje Error opcional reportado por el servidor o el cliente WebSocket.
 * @param onIniciarPartida Envía `start_game` cuando el host pulsa iniciar.
 * @param onSalirSala Limpia la conexión y regresa a la pantalla Juega.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaEsperaScreen(
    navController: NavController,
    pinSala: String,
    esHost: Boolean,
    jugadoresConectados: Int,
    estadoConexion: String,
    errorMensaje: String? = null,
    onIniciarPartida: () -> Unit,
    onSalirSala: () -> Unit
) {
    val isMenuOpen = remember { mutableStateOf(false) }
    val estaConectado = estadoConexion.equals("connected", ignoreCase = true)

    BackHandler {
        onSalirSala()
        navController.popBackStack("juega", inclusive = false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F6FC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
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
                            text = "Sala de espera",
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!errorMensaje.isNullOrBlank()) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMensaje,
                                color = Color(0xFFB91C1C),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Text(
                        text = "Código de sala",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Text(
                            text = pinSala.ifBlank { "------" },
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 6.sp,
                            color = Color(0xFF4C18C9),
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
                        )
                    }

                    Text(
                        text = if (jugadoresConectados == 1) {
                            "1 jugador conectado"
                        } else {
                            "$jugadoresConectados jugadores conectados"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D9488)
                    )

                    Text(
                        text = "Estado: $estadoConexion",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    if (!esHost) {
                        Spacer(modifier = Modifier.height(8.dp))
                        CircularProgressIndicator(color = Color(0xFF7C3AED))
                        Text(
                            text = "Esperando a que el anfitrión inicie la partida...",
                            fontSize = 14.sp,
                            color = Color(0xFF4C18C9),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (esHost) {
                        Button(
                            onClick = onIniciarPartida,
                            enabled = estaConectado,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(55.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF7C3AED),
                                disabledContainerColor = Color(0xFFB4A5EE)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = if (estaConectado) "Iniciar partida" else "Conectando...",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            onSalirSala()
                            navController.popBackStack("juega", inclusive = false)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Salir de la sala",
                            color = Color(0xFF4C18C9),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (isMenuOpen.value) {
            MenuDrawer(
                currentRoute = "juega",
                navController = navController,
                onDismiss = { isMenuOpen.value = false },
                onBeforeNavigate = onSalirSala
            )
        }
    }
}