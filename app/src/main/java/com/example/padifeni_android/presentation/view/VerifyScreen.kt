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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.padifeni_android.presentation.viewmodel.VerifyViewModel
import com.example.padifeni_android.R

@Composable
fun VerifyCodeScreen(
    correo: String,
    viewModel: VerifyViewModel,
    onVerifiedSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    val code by viewModel.code
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage

    var pinList by remember { mutableStateOf(listOf("", "", "", "", "", "")) }
    val focusRequesters = remember { List(6) { FocusRequester() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo_name),
            contentDescription = "Logo",
            modifier = Modifier
                .width(210.dp)
                .height(70.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Ingresa el código\nde verificación",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4C18C9),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Enviamos un código al correo\n$correo",
            fontSize = 14.sp,
            color = Color(0xFF9370DB),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (i in 0..5) {
                OutlinedTextField(
                    value = pinList[i],
                    onValueChange = { value ->
                        if (value.length <= 1) {
                            val updatedList = pinList.toMutableList()
                            updatedList[i] = value
                            pinList = updatedList

                            // Sincronizamos el texto completo con el ViewModel combinando los 6 valores
                            viewModel.onCodeChanged(pinList.joinToString(""))

                            // Salto automático al siguiente cuadro si escribió un dígito
                            if (value.isNotEmpty() && i < 5) {
                                focusRequesters[i + 1].requestFocus()
                            }
                        }
                    },
                    modifier = Modifier
                        .width(48.dp)
                        .height(56.dp)
                        .focusRequester(focusRequesters[i]),
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.Center,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4C18C9)
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = if (i == 5) ImeAction.Done else ImeAction.Next
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMessage!!, color = Color.Red, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Volver a enviar codigo",
            fontSize = 14.sp,
            color = Color(0xFFBFA8FF),
            modifier = Modifier.clickable { /* Acción reenviar */ }
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = { viewModel.verifyCode(correo, onVerifiedSuccess) },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C18C9)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                if (isLoading) "Verificando..." else "Siguiente",
                color = Color.White,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "< Regresar",
            color = Color(0xFF4C18C9),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onBackClick() }
        )
    }
}