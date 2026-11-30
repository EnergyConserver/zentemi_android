package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.padifeni_android.R
import com.example.padifeni_android.data.local.LocalAudioPlayer
import com.example.padifeni_android.data.local.LocalMediaRepository
import com.example.padifeni_android.domain.model.AprendeItem
import com.example.padifeni_android.presentation.viewmodel.AprendeViewModel
import com.example.padifeni_android.presentation.viewmodel.ViewType

/**
 * Pantalla principal del catálogo de vocabulario Yühmu – Español agrupado por sección temática.
 * Administra un [LocalAudioPlayer] propio liberado mediante `DisposableEffect` y abre el filtro vía FAB.
 *
 * @param viewModel ViewModel compartido del catálogo de Aprende.
 * @param navController Controlador de navegación principal.
 * @param onMenuClick Callback opcional para apertura externa del menú lateral.
 * @param onFabClick Callback opcional de acción del botón flotante.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AprendeScreen(
    viewModel: AprendeViewModel,
    navController: NavController,
    onMenuClick: () -> Unit = {},
    onFabClick: () -> Unit = {}
) {
    val items = viewModel.items.value
    val categories = viewModel.categories.value
    val viewType = viewModel.viewType.value
    val selectedCategories = viewModel.selectedCategories.value
    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value
    val isMenuOpen = remember { mutableStateOf(false) }
    val context = LocalContext.current
    val mediaRepository = remember(context) { LocalMediaRepository(context) }
    val audioPlayer = remember(context, mediaRepository) {
        LocalAudioPlayer(context, mediaRepository)
    }

    LaunchedEffect(Unit) {
        if (items.isEmpty() && errorMessage == null && !isLoading) {
            viewModel.loadData()
        }
    }

    DisposableEffect(audioPlayer) {
        onDispose {
            audioPlayer.release()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate("aprende_filtro") },
                    containerColor = Color(0xFF6B46C1),
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.tune),
                        contentDescription = "Filtro"
                    )
                }
            },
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { isMenuOpen.value = true }) {
                                Icon(painter = painterResource(id = R.drawable.sort), contentDescription = "Menú", tint = Color(0xFF4C18C9))
                            }
                            Text(text = "Aprende", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBFA8FF))
                        }
                        Image(painter = painterResource(id = R.drawable.ic_logo_name), contentDescription = "Logo", modifier = Modifier.width(140.dp).height(46.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF4C18C9))
                        }
                    }

                    errorMessage != null && items.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = errorMessage,
                                color = Color(0xFF4C18C9),
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.loadData() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C18C9))
                            ) {
                                Text("Reintentar", color = Color.White)
                            }
                        }
                    }

                    else -> {
                        val activeCategories = if (selectedCategories.contains("todo") || selectedCategories.isEmpty()) {
                            categories.filter { it.id != "todo" }
                        } else {
                            categories.filter { selectedCategories.contains(it.id) }
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp)
                        ) {
                            activeCategories.forEach { category ->
                                val sectionItems = items.filter { it.category == category.id }

                                if (sectionItems.isNotEmpty()) {
                                    item(key = "header_${category.id}") {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.learn_icon),
                                                    contentDescription = null,
                                                    tint = Color(0xFFBFA8FF),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Sección: ${category.name}",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF9370DB)
                                                )
                                            }
                                            HorizontalDivider(
                                                color = Color(0xFFBFA8FF).copy(alpha = 0.5f),
                                                thickness = 1.dp,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )
                                        }
                                    }

                                    items(
                                        items = sectionItems,
                                        key = { item -> "${category.id}_${item.id}_${item.title}" }
                                    ) { item ->
                                        if (viewType == ViewType.GRID) {
                                            AprendeCard(
                                                item = item,
                                                onPlayAudio = { uuid -> audioPlayer.toggleByUuid(uuid, uuid) }
                                            )
                                        } else {
                                            AprendeListItem(
                                                item = item,
                                                onPlayAudio = { uuid -> audioPlayer.toggleByUuid(uuid, uuid) }
                                            )
                                        }
                                    }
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
            currentRoute = "aprende",
            navController = navController,
            onDismiss = { isMenuOpen.value = false },
        )
    }
}

/** Fila compacta de vocabulario (sin imagen) con texto en yühmu/español y botón de audio. */
@Composable
fun AprendeListItem(
    item: AprendeItem,
    onPlayAudio: (String) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = item.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4C18C9))
                Text(text = item.subtitle, fontSize = 14.sp, color = Color(0xFFA5A1B3))
            }
            IconButton(onClick = { onPlayAudio(item.id) }) {
                Icon(painter = painterResource(id = R.drawable.sound), contentDescription = "Audio", tint = Color(0xFF7C3AED))
            }
        }
    }
}

/** Tarjeta visual de vocabulario para vista en cuadrícula con imagen, título en yühmu, traducción y audio. */
@Composable
fun AprendeCard(
    item: AprendeItem,
    onPlayAudio: (String) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .width(250.dp)
            .aspectRatio(208f / 254f),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Image(
                    painter = painterResource(id = item.imageRes),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { onPlayAudio(item.id) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(36.dp)
                        .background(Color(0xFF7C3AED).copy(alpha = 0.7f), shape = CircleShape)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.sound),
                        contentDescription = "Audio",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = item.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4C18C9)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.subtitle,
                    fontSize = 14.sp,
                    color = Color(0xFFA5A1B3),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}