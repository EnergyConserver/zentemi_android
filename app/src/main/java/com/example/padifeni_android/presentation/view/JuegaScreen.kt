package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.padifeni_android.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuegaScreen(
    navController: NavController
) {
    var codigoJuego by remember { mutableStateOf("") }
    var codigoError by remember { mutableStateOf(false) } // Variable de estado para controlar el error
    val isMenuOpen = remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color(0xFF6A29FF)
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // 1. BARRA SUPERIOR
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
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                // 2. CONTENIDO CENTRAL
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_w),
                        contentDescription = "Logo Zentemi",
                        modifier = Modifier
                            .width(260.dp)
                            .height(130.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(50.dp))

                    OutlinedTextField(
                        value = codigoJuego,
                        onValueChange = {
                            codigoJuego = it
                            if (it.isNotBlank()) codigoError = false // Limpia el error al escribir
                        },
                        placeholder = {
                            Text(
                                text = "Ingresa código de juego.",
                                color = Color(0xFF9370DB),
                                fontWeight = FontWeight.Medium
                            )
                        },
                        isError = codigoError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            disabledContainerColor = Color.White,
                            errorContainerColor = Color.White, // Mantiene el fondo blanco incluso con error
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            errorBorderColor = Color.Red // Contorno rojo al haber error
                        ),
                        singleLine = true
                    )

                    // Texto de aviso en caso de error
                    if (codigoError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "El código de juego es obligatorio",
                            color = Color.Red,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Botón Entrar con validación de campo vacío
                    Button(
                        onClick = {
                            codigoError = codigoJuego.isBlank()
                            if (!codigoError) {
                                navController.navigate("partida_en_curso/$codigoJuego")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Entrar",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Crear tu propio pin de juego.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            navController.navigate("crear_partida")
                        }
                    )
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