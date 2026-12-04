package com.example.padifeni_android.presentation.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.padifeni_android.R

private data class HablanteItem(
    val id: String,
    val nombre: String,
    val rolExpandido: String = "Hablante de Yuhmu",
    val parrafos: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SobreNosotrosScreen(
    navController: NavController,
    onBeforeNavigate: () -> Unit = {}
) {
    val isMenuOpen = remember { mutableStateOf(false) }
    val hablantesExpandidos = remember { mutableStateListOf<String>() }

    val hablantes = remember {
        listOf(
            HablanteItem(
                id = "concepcion",
                nombre = "Concepción Verdad Gaspar",
                rolExpandido = "Hablante de Yuhmu",
                parrafos = listOf(
                    "Concepción Verdad Gaspar, de 80 años, creció escuchando y hablando Yuhmu en casa junto a sus padres, mientras que en la escuela se comunicaba en español. De esta manera, creció entre ambas lenguas.",
                    "Nos comparte que durante su infancia existía mucha discriminación hacia quienes hablaban Yuhmu, situación que incluso llegó a hacerla sentir pena de utilizarlo.",
                    "Con el tiempo, reconoce el valor y la belleza de su lengua y conserva recuerdos importantes relacionados con ella, entre ellos una ocasión en la que el Yuhmu ayudó a su hermana y a ella a salir de una situación peligrosa."
                )
            ),
            HablanteItem(
                id = "manuel",
                nombre = "Manuel Mexicano",
                rolExpandido = "Hablante de Yuhmu",
                parrafos = listOf(
                    "Manuel Mexicano ha acompañado la transmisión oral del Yuhmu en su comunidad, compartiendo palabras, expresiones cotidianas y memorias de la vida en Ixtenco.",
                    "Su participación ayuda a que las nuevas generaciones escuchen la pronunciación auténtica y conozcan el significado cultural detrás de cada término."
                )
            ),
            HablanteItem(
                id = "juan",
                nombre = "Juan Cajero",
                rolExpandido = "Hablante de Yuhmu",
                parrafos = listOf(
                    "Juan Cajero preserva saberes y relatos vinculados a la lengua Yuhmu, fortaleciendo el puente entre los hablantes mayores y quienes comienzan a aprenderla.",
                    "Cada testimonio y registro de voz contribuye a mantener viva una lengua que forma parte esencial de la historia de Ixtenco."
                )
            )
        )
    }

    val fondoPantalla = Color(0xFFF8F6FC)
    val moradoOscuro = Color(0xFF4C18C9)
    val moradoMedio = Color(0xFF6D28D9)
    val moradoClaro = Color(0xFFBFA8FF)
    val lavandaSuave = Color(0xFFEDE8F8)
    val bordeTarjeta = Color(0xFFD8CEFA)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
    ) {
        Scaffold(
            containerColor = fondoPantalla
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // 1. BARRA SUPERIOR FIJA
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 10.dp,
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(lavandaSuave, CircleShape)
                                    .clickable { isMenuOpen.value = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "☰",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = moradoOscuro
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Sobre\nnosotros",
                                fontSize = 20.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = moradoClaro
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo),
                                contentDescription = "Emblema Zentemi",
                                modifier = Modifier.size(34.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Zentemi",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Medium,
                                fontStyle = FontStyle.Italic,
                                color = moradoClaro
                            )
                        }
                    }
                }

                // 2. CONTENIDO SCROLLABLE
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp),
                    contentPadding = PaddingValues(top = 24.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    // NUESTRA HISTORIA
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Nuestra historia",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = moradoOscuro
                            )
                            Text(
                                text = "Cuando una lengua muere, una forma de ver al mundo desaparece para siempre.",
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = moradoMedio
                            )
                            Text(
                                text = "En Ixtenco innovamos digitalmente para conectar la sabiduría de los sabios hablantes con las nuevas generaciones, manteniendo vivo el orgullo Yumhu.",
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = moradoMedio
                            )
                            Text(
                                text = "#LenguaYumhu #Libertad",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = moradoOscuro
                            )
                        }
                    }

                    // MISIÓN
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = lavandaSuave,
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Misión",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = moradoOscuro
                                )
                                Text(
                                    text = "Preservar y revitalizar la lengua Yumhu en Ixtenco, Tlaxcala, mediante el desarrollo de herramientas tecnológicas interactivas y accesibles que conecten el conocimiento de los hablantes con el interés digital de las nuevas generaciones, promoviendo el orgullo por la identidad cultural.",
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    color = moradoMedio
                                )
                            }
                        }
                    }

                    // VISIÓN
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = lavandaSuave,
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Visión",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = moradoOscuro
                                )
                                Text(
                                    text = "Ser una plataforma digital de aprendizaje lingüístico y cultural que sirva de referencia en la región, logrando detener la pérdida de la lengua Yumhu además de expandir nuestra tecnología hacia la preservación de otras lenguas indígenas en peligro de extinción, inspirando un movimiento de difusión del patrimonio originario a través de la innovación digital",
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    color = moradoMedio
                                )
                            }
                        }
                    }

                    // NUESTROS ALIADOS
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Nuestros aliados",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = moradoOscuro
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.5.dp, bordeTarjeta)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(lavandaSuave, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "RA",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = moradoMedio
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "Rafael Alarcón Montero",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = moradoOscuro
                                            )
                                            Text(
                                                text = "Cronista y asesor lingüístico",
                                                fontSize = 12.sp,
                                                color = Color(0xFF9CA3AF)
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Guía y asesor en el desarrollo de los contenidos en Yuhmu.",
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp,
                                        color = moradoMedio,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // NUESTROS HABLANTES
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Nuestros hablantes",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = moradoOscuro,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Text(
                                text = "Conoce las historias de quienes\nmantienen viva nuestra lengua.",
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                color = moradoMedio,
                                textAlign = TextAlign.Center
                            )

                            hablantes.forEach { hablante ->
                                val expandido = hablantesExpandidos.contains(hablante.id)

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (expandido) {
                                                hablantesExpandidos.remove(hablante.id)
                                            } else {
                                                hablantesExpandidos.add(hablante.id)
                                            }
                                        },
                                    color = Color.White,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.5.dp, bordeTarjeta)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .background(lavandaSuave, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (expandido) "−" else "+",
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = moradoMedio
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = hablante.nombre,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = moradoOscuro
                                                )
                                                Text(
                                                    text = if (expandido) hablante.rolExpandido else "Conoce su historia",
                                                    fontSize = 14.sp,
                                                    color = moradoMedio
                                                )
                                            }
                                            Text(
                                                text = if (expandido) "▲" else "▼",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = moradoMedio
                                            )
                                        }

                                        AnimatedVisibility(
                                            visible = expandido,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                                hablante.parrafos.forEach { parrafo ->
                                                    Text(
                                                        text = parrafo,
                                                        fontSize = 15.sp,
                                                        lineHeight = 22.sp,
                                                        color = moradoMedio
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // PIE CON EMBLEMA Y UBICACIÓN
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo),
                                contentDescription = "Zentemi",
                                modifier = Modifier.size(84.dp),
                                contentScale = ContentScale.Fit
                            )
                            Text(
                                text = "Ixtenco, Tlaxcala, México",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = moradoOscuro
                            )
                        }
                    }
                }
            }
        }
    }

    if (isMenuOpen.value) {
        MenuDrawer(
            currentRoute = "sobre_nosotros",
            navController = navController,
            onDismiss = { isMenuOpen.value = false },
            onBeforeNavigate = onBeforeNavigate
        )
    }
}