package com.example.padifeni_android.presentation.view

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.CartaOpcion
import com.example.padifeni_android.domain.model.ModalidadContenido
import com.example.padifeni_android.domain.model.PreguntaActual
import com.example.padifeni_android.presentation.viewmodel.JuegaSessionViewModel
import java.util.Locale

/**
 * Pantalla principal de partida activa.
 * Muestra temporizador regresivo sincronizado, contador de rondas, puntaje del jugador,
 * la pregunta central multimodal y el abanico animado de cartas de respuesta.
 *
 * @param navController Controlador de navegación.
 * @param viewModel ViewModel compartido [JuegaSessionViewModel] que gestiona rondas y respuestas.
 */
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
        null -> null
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

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!state.errorMensaje.isNullOrBlank()) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Text(
                                text = state.errorMensaje,
                                color = Color(0xFFB91C1C),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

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

                        Column(horizontalAlignment = Alignment.End) {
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

                            if (state.yaRespondioRonda) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFEDE9FE)
                                ) {
                                    Text(
                                        text = "Respuesta enviada",
                                        color = Color(0xFF5B21B6),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (feedbackTexto != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (state.ultimaRespuestaCorrecta == true) {
                                Color(0xFFD1FAE5)
                            } else {
                                Color(0xFFFEE2E2)
                            }
                        ) {
                            Text(
                                text = feedbackTexto,
                                color = if (state.ultimaRespuestaCorrecta == true) {
                                    Color(0xFF065F46)
                                } else {
                                    Color(0xFF991B1B)
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    PreguntaCirculoUnificado(
                        pregunta = state.pregunta,
                        estaReproduciendo = state.audioReproduciendoseId == "question",
                        onToggleAudio = { viewModel.toggleAudioPregunta() }
                    )
                }

                if (state.pregunta == null || state.opcionesCartas.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 36.dp)
                    ) {
                        CircularProgressIndicator(color = Color(0xFF7C3AED))
                        Text(
                            text = "Esperando la siguiente ronda...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF4C18C9)
                        )
                    }
                } else {
                    AbanicoCartasRespuesta(
                        cartas = state.opcionesCartas,
                        cartaSeleccionadaId = state.cartaSeleccionadaId,
                        yaRespondio = state.yaRespondioRonda,
                        ultimaRespuestaCorrecta = state.ultimaRespuestaCorrecta,
                        equippedCardRes = state.equippedCardRes ?: R.drawable.morado,
                        onSeleccionarCarta = { cartaId ->
                            viewModel.seleccionarYEnviarRespuesta(cartaId)
                        }
                    )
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

/**
 * Contenedor circular de `216.dp` que renderiza la pregunta actual según su modalidad (`AUDIO`, `IMAGE` o `TEXT`).
 */
@Composable
private fun PreguntaCirculoUnificado(
    pregunta: PreguntaActual?,
    estaReproduciendo: Boolean,
    onToggleAudio: () -> Unit
) {
    Surface(
        modifier = Modifier.size(216.dp),
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(3.dp, Color(0xFFEDE9FE))
    ) {
        if (pregunta == null) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator(color = Color(0xFF7C3AED))
            }
            return@Surface
        }

        when (pregunta.modalidad) {
            ModalidadContenido.AUDIO -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (estaReproduciendo) Color(0xFF6D28D9) else Color(0xFFF5F3FF)
                        )
                        .clickable { onToggleAudio() }
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                if (estaReproduciendo) Color.White.copy(alpha = 0.22f) else Color(0xFF7C3AED),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.sound),
                            contentDescription = if (estaReproduciendo) "Pausar audio" else "Reproducir audio",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (estaReproduciendo) "Reproduciendo..." else "Escuchar pregunta",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (estaReproduciendo) Color.White else Color(0xFF4C18C9),
                        textAlign = TextAlign.Center
                    )
                }
            }

            ModalidadContenido.IMAGE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (pregunta.imageRes != null) {
                        Image(
                            painter = painterResource(id = pregunta.imageRes),
                            contentDescription = "Imagen de pregunta",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = pregunta.content,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4C18C9),
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            ModalidadContenido.TEXT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pregunta.content,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4C18C9),
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Abanico interactivo de cartas de respuesta decorado con el diseño equipado en Tienda.
 * Solo admite contenido visual o textual (`IMAGE` o `TEXT`) y bloquea nuevas pulsaciones tras responder.
 */
@Composable
private fun AbanicoCartasRespuesta(
    cartas: List<CartaOpcion>,
    cartaSeleccionadaId: String?,
    yaRespondio: Boolean,
    ultimaRespuestaCorrecta: Boolean?,
    equippedCardRes: Int,
    onSeleccionarCarta: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 26.dp),
        horizontalArrangement = Arrangement.spacedBy((-14).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        cartas.forEachIndexed { index, carta ->
            val esSeleccionada = cartaSeleccionadaId == carta.id
            val rotacionBase = when (index) {
                0 -> -7f
                1 -> 1.5f
                else -> 8f
            }
            val offsetYBase = when (index) {
                0 -> 6.dp
                1 -> (-4).dp
                else -> 6.dp
            }

            val scaleAnim by animateFloatAsState(
                targetValue = if (esSeleccionada) 1.05f else 1f,
                label = "cardScale"
            )
            val translationYAnim by animateFloatAsState(
                targetValue = if (esSeleccionada) -10f else 0f,
                label = "cardLift"
            )
            val rotationAnim by animateFloatAsState(
                targetValue = if (esSeleccionada) 0f else rotacionBase,
                label = "cardRotation"
            )

            val bordeColor = when {
                esSeleccionada && ultimaRespuestaCorrecta == true -> Color(0xFF10B981)
                esSeleccionada && ultimaRespuestaCorrecta == false -> Color(0xFFEF4444)
                esSeleccionada -> Color.White
                else -> Color.Transparent
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(182.dp)
                    .offset(y = offsetYBase)
                    .zIndex(if (esSeleccionada) 10f else index.toFloat())
                    .graphicsLayer {
                        scaleX = scaleAnim
                        scaleY = scaleAnim
                        translationY = translationYAnim
                        rotationZ = rotationAnim
                    }
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (!yaRespondio) {
                                Modifier.clickable { onSeleccionarCarta(carta.id) }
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
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (esSeleccionada) 12.dp else 6.dp
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = equippedCardRes),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        when (carta.modalidad) {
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
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            ModalidadContenido.TEXT,
                            ModalidadContenido.AUDIO -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = carta.content,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (esSeleccionada) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(24.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✓",
                                    color = Color(0xFF4C18C9),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}