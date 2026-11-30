package com.example.proyecto_final_eventia.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

// Presenta la intro animada y luego deja que la navegación abra login o contenido.
@Composable
fun SplashScreen(
    onReady: (destination: String) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val destination by viewModel.destination.collectAsState()
    val assembly = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        assembly.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = SPLASH_ANIMATION_DURATION_MS.toInt() - 180,
                easing = FastOutSlowInEasing
            )
        )
    }
    LaunchedEffect(destination) {
        destination?.let(onReady)
    }

    val wordmarkVisibility = ((assembly.value - 0.24f) / 0.48f).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF071326),
                        Color(0xFF102B50),
                        Color(0xFF09182F)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                val settleProgress = ((assembly.value - 0.72f) / 0.28f).coerceIn(0f, 1f)
                val bounce = 1f + sin(settleProgress * 2f * PI.toFloat()) * (1f - settleProgress) * 0.07f
                EventiaMark(
                    progress = assembly.value,
                    modifier = Modifier
                        .size(92.dp)
                        .graphicsLayer {
                            scaleX = bounce
                            scaleY = bounce
                            rotationZ = sin(settleProgress * 2f * PI.toFloat()) * (1f - settleProgress) * 3f
                        }
                )
                Spacer(Modifier.width(14.dp))
                Column(
                    modifier = Modifier.graphicsLayer {
                        alpha = wordmarkVisibility
                        translationX = (1f - wordmarkVisibility) * 18.dp.toPx()
                    }
                ) {
                    Text(
                        text = "Eventia",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = Color.White
                    )
                    Text(
                        text = "Descubrí eventos cerca tuyo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .size(width = 42.dp, height = 2.dp)
                    .graphicsLayer { alpha = wordmarkVisibility * 0.65f }
                    .background(Color(0xFF79B8FF))
            )
        }
    }
}