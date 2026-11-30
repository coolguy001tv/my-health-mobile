package com.coolguy.workbench.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val DURATION_MS = 2000

private class Piece(
    val angle: Float,
    val speed: Float, // dp per second, radial
    val delay: Float, // seconds
    val width: Float, // dp
    val height: Float,
    val color: Color,
    val rotation: Float, // radians
    val spin: Float, // radians per second
)

// One full-screen burst from `center` per `trigger` increment; draws nothing once finished.
@Composable
fun Confetti(trigger: Int, center: Offset?, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }
    val primary = MaterialTheme.colorScheme.primary
    val pieces = remember(trigger) {
        val random = Random(trigger)
        val palette = listOf(
            primary,
            Color(0xFF7D5260),
            Color(0xFF2E7D32),
            Color(0xFFE8A33D),
            Color(0xFF00897B),
        )
        List(80) { index ->
            Piece(
                angle = random.nextFloat() * 2f * PI.toFloat(),
                speed = 120f + random.nextFloat() * 380f,
                delay = random.nextFloat() * 0.1f,
                width = 6f + random.nextFloat() * 7f,
                height = 3f + random.nextFloat() * 4f,
                color = palette[index % palette.size],
                rotation = random.nextFloat() * PI.toFloat(),
                spin = (random.nextFloat() - 0.5f) * 8f,
            )
        }
    }
    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(DURATION_MS, easing = LinearEasing))
    }
    Canvas(modifier) {
        val elapsed = progress.value * DURATION_MS / 1000f
        val origin = center ?: Offset(size.width / 2f, size.height * 0.3f)
        val gravity = 360.dp.toPx()
        for (piece in pieces) {
            val t = elapsed - piece.delay
            if (t <= 0f) continue
            val speed = piece.speed.dp.toPx()
            val x = origin.x + cos(piece.angle) * speed * t
            val y = origin.y + sin(piece.angle) * speed * t + 0.5f * gravity * t * t
            // Fade over the last 0.8s so the end lands quietly.
            val alpha = ((DURATION_MS / 1000f - t) / 0.8f).coerceIn(0f, 1f)
            if (alpha <= 0f) continue
            val w = piece.width.dp.toPx()
            val h = piece.height.dp.toPx()
            withTransform({
                translate(x, y)
                rotate((piece.rotation + piece.spin * t) * 180f / PI.toFloat(), pivot = Offset.Zero)
            }) {
                drawRect(
                    color = piece.color.copy(alpha = alpha),
                    topLeft = Offset(-w / 2f, -h / 2f),
                    size = Size(w, h),
                )
            }
        }
    }
}
