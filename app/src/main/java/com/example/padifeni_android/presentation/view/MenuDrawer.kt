package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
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
import com.example.padifeni_android.data.datasource.AuthLocalDataSource
import com.example.padifeni_android.data.remote.SessionManager
import com.example.padifeni_android.data.remote.SupabaseClientInstance
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Acción global de cierre de sesión provista desde `MainActivity` para que cualquier pantalla
 * con [MenuDrawer] ejecute la limpieza completa de sesión y cachés antes de volver al login.
 */
val LocalLogoutAction = staticCompositionLocalOf<(() -> Unit)?> { null }

/**
 * Menú lateral superpuesto compartido entre los módulos principales de la aplicación.
 * Permite navegar entre Aprende, Juega, Tienda, Mi Perfil y Sobre nosotros, además de cerrar sesión.
 *
 * @param currentRoute Ruta activa para resaltar el elemento seleccionado.
 * @param navController Controlador de navegación para cambiar de módulo.
 * @param onDismiss Cierra el panel lateral.
 * @param onBeforeNavigate Hook ejecutado antes de navegar (por ejemplo para salir de una partida activa).
 */
@Composable
fun MenuDrawer(
    currentRoute: String,
    navController: NavController,
    onDismiss: () -> Unit,
    onBeforeNavigate: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val globalLogout = LocalLogoutAction.current

    fun navigateToRoute(route: String) {
        onBeforeNavigate()
        onDismiss()
        navController.navigate(route) {
            popUpTo("aprende") { inclusive = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { onDismiss() }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .width(280.dp)
                .clickable(enabled = false) {},
            color = Color.White,
            shape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 40.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            color = Color(0xFF7C3AED),
                            shape = RoundedCornerShape(bottomEnd = 40.dp)
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_name_w),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .width(240.dp)
                            .height(80.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                MenuItem(icon = R.drawable.ic_book, title = "Aprende", isSelected = currentRoute == "aprende") {
                    navigateToRoute("aprende")
                }
                MenuItem(icon = R.drawable.ic_control, title = "Juega", isSelected = currentRoute == "juega") {
                    navigateToRoute("juega")
                }
                MenuItem(icon = R.drawable.ic_tienda, title = "Tienda", isSelected = currentRoute == "tienda") {
                    navigateToRoute("tienda")
                }
                MenuItem(icon = R.drawable.ic_profile, title = "Mi Perfil", isSelected = currentRoute == "perfil") {
                    navigateToRoute("perfil")
                }
                MenuItem(icon = R.drawable.ic_info, title = "Sobre nosotros", isSelected = currentRoute == "sobre_nosotros") {
                    navigateToRoute("sobre_nosotros")
                }

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(24.dp)
                ) {
                    Button(
                        onClick = {
                            onBeforeNavigate()
                            onDismiss()
                            if (globalLogout != null) {
                                globalLogout()
                            } else {
                                coroutineScope.launch {
                                    withContext(NonCancellable) {
                                        SessionManager.setToken(null)
                                        val localDataSource = AuthLocalDataSource(navController.context.applicationContext)
                                        localDataSource.setLoggedIn(false)
                                        runCatching { SupabaseClientInstance.client.auth.signOut() }
                                        runCatching { SupabaseClientInstance.client.auth.clearSession() }
                                    }
                                    navController.navigate("inicio") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF383C)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_logout),
                            contentDescription = "Cerrar sesión",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Cerrar sesión", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** Elemento de navegación individual dentro de [MenuDrawer]. */
@Composable
fun MenuItem(icon: Int, title: String, isSelected: Boolean = false, onClick: () -> Unit) {
    val itemColor = if (isSelected) Color(0xFF5B21B6) else Color(0xFF6A29FF)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = title,
            tint = itemColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(20.dp))
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = itemColor
        )
    }
}