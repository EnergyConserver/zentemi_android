package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.CartaOpcion
import com.example.padifeni_android.domain.model.ModalidadContenido
import com.example.padifeni_android.domain.model.PreguntaActual
import com.example.padifeni_android.presentation.viewmodel.JuegaSessionViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartidaEnCursoScreen(
    navController: NavController,
    viewModel: JuegaSessionViewModel
) {
    val state = viewModel.state.value
    val isMenuOpen = remember { mutableStateOf(false) }

    val minutos = state.segundosRestantes / 60
    val segundos = state.segundosRestantes % 60
    val tiempoFormateado = String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos)

    val feedbackTexto = when (state.ultimaRespuestaCorrecta) {
        true -> "¡Correcto! +${state.puntosGanadosRonda} pts"
        false -> "Respuesta incorrecta"
        null -> if (state.yaRespondioRonda) "Respuesta enviada, esperando ronda..." else null
    }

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
                    .padding(horizontal = 20.dp)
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
                        Column {
                            Text(text = "Tiempo restante", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                text = tiempoFormateado,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0D9488)
                            )
                            if (state.totalRondas > 0) {
                                Text(
                                    text = "Ronda ${state.rondaActual}/${state.totalRondas}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF4C18C9)
                                )
                            }
                        }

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
                                    Text(
                                        text = "Tú",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF4C18C9)
                                    )
                                    Text(
                                        text = "${state.tusPuntos} puntos",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (feedbackTexto != null) {
                        Text(
                            text = feedbackTexto,
                            color = when (state.ultimaRespuestaCorrecta) {
                                true -> Color(0xFF0D9488)
                                false -> Color(0xFFDC2626)
                                null -> Color(0xFF7C3AED)
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // ÁREA DE PREGUNTA MULTIMODAL
                    PreguntaMultimodalView(
                        pregunta = state.pregunta,
                        estaReproduciendo = state.audioReproduciendoseId == "question",
                        onToggleAudio = { viewModel.toggleAudioPregunta() }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 3. OPCIONES DE RESPUESTA MULTIMODALES
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.opcionesCartas.forEachIndexed { index, carta ->
                            val esSeleccionada = state.cartaSeleccionadaId == carta.id
                            val audioActivo = state.audioReproduciendoseId == carta.id
                            val bordeColor = when {
                                esSeleccionada && state.ultimaRespuestaCorrecta == true -> Color(0xFF10B981)
                                esSeleccionada && state.ultimaRespuestaCorrecta == false -> Color(0xFFEF4444)
                                esSeleccionada -> Color(0xFF7C3AED)
                                else -> Color.Transparent
                            }

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(185.dp)
                                    .then(
                                        if (carta.modalidad != ModalidadContenido.AUDIO && !state.yaRespondioRonda) {
                                            Modifier.clickable { viewModel.seleccionarYEnviarRespuesta(carta.id) }
                                        } else {
                                            Modifier
                                        }
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                border = if (bordeColor != Color.Transparent) {
                                    BorderStroke(3.dp, bordeColor)
                                } else {
                                    null
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = when (index) {
                                        0 -> Color(0xFF1E1B4B)
                                        1 -> Color(0xFF130F30)
                                        else -> Color(0xFF0F0C29)
                                    }
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (state.equippedCardRes != null) {
                                        Image(
                                            painter = painterResource(id = state.equippedCardRes),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop,
                                            alpha = 0.35f
                                        )
                                    }

                                    CartaRespuestaContenido(
                                        carta = carta,
                                        audioActivo = audioActivo,
                                        yaRespondio = state.yaRespondioRonda,
                                        onToggleAudio = { viewModel.toggleAudioCarta(carta) },
                                        onSeleccionar = { viewModel.seleccionarYEnviarRespuesta(carta.id) }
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
                onDismiss = { isMenuOpen.value = false },
                onBeforeNavigate = { viewModel.salirDePartida() }
            )
        }
    }
}

@Composable
private fun PreguntaMultimodalView(
    pregunta: PreguntaActual?,
    estaReproduciendo: Boolean,
    onToggleAudio: () -> Unit
) {
    if (pregunta == null) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .background(Color(0xFFC4B5FD), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    when (pregunta.modalidad) {
        ModalidadContenido.AUDIO -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(
                            if (estaReproduciendo) Color(0xFF4C18C9) else Color(0xFFC4B5FD),
                            CircleShape
                        )
                        .clickable { onToggleAudio() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.sound),
                        contentDescription = "Reproducir audio de pregunta",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (estaReproduciendo) "Reproduciendo audio..." else "Toca para escuchar",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4C18C9)
                )
            }
        }

        ModalidadContenido.IMAGE -> {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .width(170.dp)
                    .height(145.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (pregunta.imageRes != null) {
                        Image(
                            painter = painterResource(id = pregunta.imageRes),
                            contentDescription = "Imagen de pregunta",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Text(
                            text = pregunta.content,
                            fontSize = 14.sp,
                            color = Color(0xFF4C18C9),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        ModalidadContenido.TEXT -> {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pregunta.content,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4C18C9),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CartaRespuestaContenido(
    carta: CartaOpcion,
    audioActivo: Boolean,
    yaRespondio: Boolean,
    onToggleAudio: () -> Unit,
    onSeleccionar: () -> Unit
) {
    when (carta.modalidad) {
        ModalidadContenido.AUDIO -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onToggleAudio,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            if (audioActivo) Color(0xFF7C3AED) else Color.White.copy(alpha = 0.16f),
                            CircleShape
                        )
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.sound),
                        contentDescription = "Escuchar opción de audio",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = if (audioActivo) "Sonando..." else "Audio",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Button(
                    onClick = onSeleccionar,
                    enabled = !yaRespondio,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                ) {
                    Text(
                        text = "Elegir",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        ModalidadContenido.IMAGE -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                if (carta.imageRes != null) {
                    Image(
                        painter = painterResource(id = carta.imageRes),
                        contentDescription = carta.content,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = carta.content,
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        ModalidadContenido.TEXT -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = carta.content,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}