package com.example.proyecto_final_eventia.ui.splash

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.sin

/** Marca vectorial de ubicación y entrada de evento, ensamblada por fragmentos. */
@Composable
// Dibuja la marca vectorial: pin y entrada se arman con fragmentos y efectos.
internal fun EventiaMark(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val unit = size.minDimension / 100f
        val originX = (size.width - 100f * unit) / 2f
        val originY = (size.height - 100f * unit) / 2f
        val center = Offset(originX + 50f * unit, originY + 50f * unit)

        // Un halo breve acompaña el armado del símbolo y desaparece antes del cierre.
        val haloProgress = ((progress - 0.04f) / 0.68f).coerceIn(0f, 1f)
        val haloAlpha = sin(haloProgress * PI).toFloat() * 0.42f
        val haloRadius = (18f + 48f * haloProgress) * unit
        if (haloAlpha > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF69B7FF).copy(alpha = haloAlpha), Color.Transparent),
                    center = center,
                    radius = haloRadius
                ),
                radius = haloRadius,
                center = center
            )
        }

        fun piece(path: Path, startsAt: Float, x: Float, y: Float, rotation: Float) {
            val local = ((progress - startsAt) / (1f - startsAt)).coerceIn(0f, 1f)
            val eased = local * local * (3f - 2f * local)
            withTransform({
                translate(
                    left = originX + x * unit * (1f - eased),
                    top = originY + y * unit * (1f - eased)
                )
                rotate(rotation * (1f - eased), pivot = Offset(50f, 50f))
                scale(unit, unit, pivot = Offset.Zero)
            }) {
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = eased),
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        val pinLeft = Path().apply {
            moveTo(50f, 10f)
            cubicTo(31f, 10f, 17f, 25f, 17f, 44f)
            cubicTo(17f, 61f, 36f, 79f, 50f, 91f)
        }
        val pinRight = Path().apply {
            moveTo(50f, 10f)
            cubicTo(69f, 10f, 83f, 25f, 83f, 44f)
            cubicTo(83f, 61f, 64f, 79f, 50f, 91f)
        }
        val ticketLeft = Path().apply {
            moveTo(48f, 33f)
            lineTo(36f, 33f)
            quadraticTo(31f, 33f, 31f, 38f)
            lineTo(31f, 42f)
            lineTo(36f, 47f)
            lineTo(31f, 52f)
            lineTo(31f, 56f)
            quadraticTo(31f, 61f, 36f, 61f)
            lineTo(48f, 61f)
            close()
        }
        val ticketRight = Path().apply {
            moveTo(52f, 33f)
            lineTo(64f, 33f)
            quadraticTo(69f, 33f, 69f, 38f)
            lineTo(69f, 42f)
            lineTo(64f, 47f)
            lineTo(69f, 52f)
            lineTo(69f, 56f)
            quadraticTo(69f, 61f, 64f, 61f)
            lineTo(52f, 61f)
            close()
        }
        val perforation = Path().apply {
            moveTo(50f, 39f)
            lineTo(50f, 43f)
            moveTo(50f, 49f)
            lineTo(50f, 55f)
        }

        piece(pinLeft, 0f, -34f, 20f, -32f)
        piece(pinRight, 0.06f, 34f, -22f, 32f)
        piece(ticketLeft, 0.13f, -28f, -26f, -45f)
        piece(ticketRight, 0.19f, 30f, 25f, 45f)
        piece(perforation, 0.28f, 0f, 22f, 0f)

        // Destellos cortos marcan el punto donde cada fragmento encuentra su lugar.
        val sparks = listOf(
            Triple(Offset(50f, 10f), Offset(-13f, -9f), 0.22f),
            Triple(Offset(17f, 44f), Offset(-11f, 2f), 0.29f),
            Triple(Offset(83f, 44f), Offset(12f, -4f), 0.36f),
            Triple(Offset(50f, 91f), Offset(4f, 13f), 0.43f),
            Triple(Offset(31f, 33f), Offset(-9f, -10f), 0.50f),
            Triple(Offset(69f, 33f), Offset(10f, -9f), 0.56f)
        )
        sparks.forEach { (target, scatter, start) ->
            val phase = ((progress - start) / 0.18f).coerceIn(0f, 1f)
            if (phase > 0f && phase < 1f) {
                val opacity = sin(phase * PI).toFloat()
                val end = Offset(originX + target.x * unit, originY + target.y * unit)
                val from = Offset(
                    end.x + scatter.x * unit * (1f - phase),
                    end.y + scatter.y * unit * (1f - phase)
                )
                drawLine(
                    color = Color(0xFF9AD5FF).copy(alpha = opacity),
                    start = from,
                    end = end,
                    strokeWidth = 2f * unit,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color.White.copy(alpha = opacity),
                    radius = 2.2f * unit,
                    center = end
                )
            }
        }
    }
}