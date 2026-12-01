package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.padifeni_android.R
import com.example.padifeni_android.presentation.viewmodel.LoginViewModel

/**
 * Pantalla de inicio de sesión por correo y contraseña.
 * Valida formato de correo y campos requeridos antes de delegar en [LoginViewModel.login].
 *
 * @param viewModel ViewModel encargado de autenticar contra Supabase y el backend.
 * @param onCrearCuentaClick Navega al flujo de registro de cuenta nueva.
 * @param onLoginSuccess Callback ejecutado tras autenticación y bootstrap exitosos.
 */
@Composable
fun IniciarSesionScreen(
    viewModel: LoginViewModel,
    onCrearCuentaClick: () -> Unit,
    onLoginSuccess:() -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var correoError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }

    var correoFormatoError by remember { mutableStateOf(false) }

    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo),
            contentDescription = "Logo",
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Iniciar sesión",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4C18C9)
        )

        Spacer(modifier = Modifier.height(48.dp))

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color.Red,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Text(
            text = "Correo",
            color = Color(0xFF4C18C9),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            placeholder = {
                Text(
                    text = "johndoe@example.com",
                    color= Color(0xFFE0DAF0)
                )},
            isError = correoError || correoFormatoError,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        if (correoError) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "El correo es obligatorio",
                color = Color.Red,
                fontSize = 12.sp
            )
        } else if (correoFormatoError) {
            Text(
                text = "Ingresa un correo válido",
                color = Color.Red,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Contraseña",
            color = Color(0xFF4C18C9),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = {
                Text(
                    text = "********",
                    color= Color(0xFFE0DAF0)
                )},
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton (
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Icon(
                        painterResource(id = if (passwordVisible) {
                            R.drawable.visibility_off
                        } else {
                            R.drawable.visibility_on
                        }),
                        contentDescription = if (passwordVisible) {
                            "Ocultar contraseña"
                        } else {
                            "Mostrar contraseña"
                        }
                    )
                }
            },
            isError = passwordError,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        if (passwordError) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "La contraseña es obligatoria",
                color = Color.Red,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = buildAnnotatedString {
                append("¿No tienes una cuenta? ")

                withStyle(
                    style = SpanStyle(
                        color = Color(0xFF5B21B6),
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    append("Crea cuenta")
                }
            },
            color = Color(0xFFA5A1B3),
            fontSize = 12.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onCrearCuentaClick()
                }
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                correoError = correo.isBlank()
                passwordError = password.isBlank()
                correoFormatoError = correo.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()
                if (!correoError && !correoFormatoError && !passwordError) {
                    viewModel.login(correo, password) {
                        onLoginSuccess()
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C18C9)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                if (isLoading) "Cargando..." else "Iniciar Sesión",
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }
}