package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.padifeni_android.R
import com.example.padifeni_android.domain.model.TiendaItem
import com.example.padifeni_android.presentation.viewmodel.TiendaViewModel

/**
 * Pantalla de Tienda e Inventario que muestra los puntos disponibles del usuario
 * y una cuadrícula de 2 columnas con los diseños de cartas comprables o equipables.
 *
 * @param viewModel ViewModel de tienda encargado de cargar, comprar y equipar artículos.
 * @param navController Controlador de navegación para el menú lateral.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiendaScreen(
    viewModel: TiendaViewModel,
    navController: NavController
) {
    val puntos = viewModel.puntos.value
    val items = viewModel.items.value
    val isLoading = viewModel.isLoading.value
    val statusMessage = viewModel.statusMessage.value
    val isMenuOpen = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (items.isEmpty() && !isLoading) {
            viewModel.loadTiendaData()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F6FC))
    ) {
        Scaffold(
            containerColor = Color(0xFFF8F6FC)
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
                                    text = "Tienda",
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

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = "Puntos disponibles",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = puntos,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D9488)
                    )

                    if (statusMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEDE9FE)
                        ) {
                            Text(
                                text = statusMessage,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF4C18C9)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isLoading && items.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF4C18C9))
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(items, key = { it.id }) { item ->
                            TiendaCard(
                                item = item,
                                onComprarClick = { viewModel.onItemClick(item) }
                            )
                        }
                    }
                }
            }
        }

        if (isMenuOpen.value) {
            MenuDrawer(
                currentRoute = "tienda",
                navController = navController,
                onDismiss = { isMenuOpen.value = false }
            )
        }
    }
}

/** Tarjeta individual de artículo en la Tienda con insignia de estado (`Equipado` / `Comprado`) y botón de acción. */
@Composable
fun TiendaCard(item: TiendaItem, onComprarClick: () -> Unit) {
    val badgeText: String? = when {
        item.isEquipped -> "Equipado"
        item.owned -> "Comprado"
        else -> null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = item.imageRes),
                    contentDescription = item.title,
                    modifier = Modifier.size(100.dp),
                    contentScale = ContentScale.Fit
                )

                if (badgeText != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = if (item.isEquipped) Color(0xFF0D9488) else Color(0xFFEDE9FE)
                    ) {
                        Text(
                            text = badgeText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isEquipped) Color.White else Color(0xFF4C18C9)
                        )
                    }
                }
            }

            Button(
                onClick = onComprarClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (item.isEquipped) Color(0xFFF3E8FF) else Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = item.title,
                    color = Color(0xFF7C3AED),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}