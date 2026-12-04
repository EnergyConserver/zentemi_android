package com.example.padifeni_android.presentation.view

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.padifeni_android.R

private val LoadingPrimaryPurple = Color(0xFF6A29FF)
private val LoadingLightPurple = Color(0xFFBEA5FF)

private val LoadingTitleFont = FontFamily(Font(R.font.supreme_extrabold, FontWeight.ExtraBold))
private val LoadingSubtitleFont = FontFamily(Font(R.font.supreme_regular, FontWeight.Normal))

/**
 * Pantalla de carga a pantalla completa con fondo morado, barras animadas en onda,
 * texto `"Cargando"` (y [message] opcional) y el logotipo blanco de PadiFeni.
 */
@Composable
fun LoadingScreen(
    message: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LoadingPrimaryPurple)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LoadingBars()

            Text(
                text = "Cargando",
                fontFamily = LoadingTitleFont,
                fontSize = 34.sp,
                color = Color.White,
                modifier = Modifier.padding(top = 28.dp)
            )

            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    fontFamily = LoadingSubtitleFont,
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Image(
                painter = painterResource(id = R.drawable.ic_logo_w),
                contentDescription = "Logo PadiFeni",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(145.dp)
            )
        }
    }
}

@Composable
private fun LoadingBars() {
    val heights = listOf(72.dp, 104.dp, 132.dp, 104.dp, 72.dp)
    val delaysMs = listOf(0, 100, 200, 300, 400)

    Row(
        modifier = Modifier.height(140.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        heights.forEachIndexed { index, barHeight ->
            LoadingBar(height = barHeight, delayMs = delaysMs[index])
        }
    }
}

@Composable
private fun LoadingBar(
    height: Dp,
    delayMs: Int
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading_bars")
    val scaleY by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(delayMs)
        ),
        label = "bar_scale_y"
    )

    Box(
        modifier = Modifier
            .width(11.dp)
            .height(height)
            .graphicsLayer { this.scaleY = scaleY }
            .clip(CircleShape)
            .background(LoadingLightPurple)
    )
}

@Preview(showBackground = true)
@Composable
private fun LoadingScreenPreview() {
    LoadingScreen()
}
