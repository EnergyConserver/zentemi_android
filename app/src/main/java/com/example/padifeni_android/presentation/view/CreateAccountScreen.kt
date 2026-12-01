package com.example.padifeni_android.presentation.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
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
import com.example.padifeni_android.presentation.viewmodel.RegisterViewModel

/**
 * Pantalla de creación de cuenta con validación reactiva de requisitos de contraseña
 * (longitud mínima, mayúscula, minúscula, dígito y símbolo).
 *
 * @param viewModel ViewModel que ejecuta el registro en Supabase y el bootstrap remoto.
 * @param onIniciarSesionClick Regresa a la pantalla de inicio de sesión.
 * @param onRegistroSuccess Callback invocado con el correo registrado al completar el flujo.
 */
@Composable
fun CrearCuentaScreen(
    viewModel: RegisterViewModel,
    onIniciarSesionClick: () -> Unit,
    onRegistroSuccess: (String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var nombreError by remember { mutableStateOf(false) }
    var correoError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var correoFormatoError by remember { mutableStateOf(false) }

    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    val hasMinLength = password.length >= 8
    val hasUpperCase = password.any { it.isUpperCase() }
    val hasLowerCase = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }
    val isPasswordValid = hasMinLength && hasUpperCase && hasLowerCase && hasDigit && hasSymbol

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
            text = "Crear cuenta",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4C18C9)
        )

        Spacer(modifier = Modifier.height(32.dp))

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
            text = "Nombre",
            color = Color(0xFF4C18C9),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
                nombreError = false
            },
            placeholder = {
                Text(
                    text = "John Doe",
                    color = Color(0xFFE0DAF0)
                )
            },
            isError = nombreError,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        if (nombreError) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "El nombre es obligatorio",
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Correo",
            color = Color(0xFF4C18C9),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
                correoError = false
                correoFormatoError = false
            },
            placeholder = {
                Text(
                    text = "johndoe@example.com",
                    color = Color(0xFFE0DAF0)
                )
            },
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
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
            )
        } else if (correoFormatoError) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Ingresa un correo válido",
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Contraseña",
            color = Color(0xFF4C18C9),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = false
            },
            placeholder = {
                Text(
                    text = "********",
                    color = Color(0xFFE0DAF0)
                )
            },
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        painterResource(
                            id = if (passwordVisible) {
                                R.drawable.visibility_off
                            } else {
                                R.drawable.visibility_on
                            }
                        ),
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
        if (passwordError && password.isBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "La contraseña es obligatoria",
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PasswordRequirementRow(text = "Mínimo 8 caracteres", met = hasMinLength)
            PasswordRequirementRow(text = "Al menos 1 mayúscula", met = hasUpperCase)
            PasswordRequirementRow(text = "Al menos 1 minúscula", met = hasLowerCase)
            PasswordRequirementRow(text = "Al menos 1 dígito", met = hasDigit)
            PasswordRequirementRow(text = "Al menos 1 símbolo", met = hasSymbol)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = buildAnnotatedString {
                append("¿Ya tienes una cuenta? ")

                withStyle(
                    style = SpanStyle(
                        color = Color(0xFF5B21B6),
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    append("Inicia sesión")
                }
            },
            color = Color(0xFFA5A1B3),
            fontSize = 12.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onIniciarSesionClick()
                }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                nombreError = nombre.isBlank()
                correoError = correo.isBlank()
                correoFormatoError = correo.isNotBlank() &&
                        !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()
                passwordError = !isPasswordValid

                if (!nombreError && !correoError && !correoFormatoError && !passwordError) {
                    viewModel.register(
                        nombre = nombre,
                        correo = correo,
                        password = password,
                        onSuccess = { correoRegistrado ->
                            onRegistroSuccess(correoRegistrado)
                        }
                    )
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
                if (isLoading) "Cargando..." else "Crear Cuenta",
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }
}

/** Indicador visual individual de cumplimiento de una regla de contraseña. */
@Composable
private fun PasswordRequirementRow(
    text: String,
    met: Boolean
) {
    val color = if (met) Color(0xFF16A34A) else Color(0xFFA5A1B3)
    val indicator = if (met) "✓" else "•"

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = indicator,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = color,
            fontSize = 12.sp,
            fontWeight = if (met) FontWeight.Medium else FontWeight.Normal
        )
    }
}