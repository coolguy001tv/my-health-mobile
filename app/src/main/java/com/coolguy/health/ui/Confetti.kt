package com.coolguy.health.ui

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

private const val FLIGHT_S = 2f // seconds a piece stays in the air
private const val FADE_S = 0.8f // alpha fades to zero over this tail
internal const val MAX_DELAY_S = 0.1f // largest random start delay
// Simulated time the animation covers. Must reach past the last piece's flight,
// otherwise delayed pieces are still drawn on the frame the animation settles on.
internal const val BURST_S = FLIGHT_S + MAX_DELAY_S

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

// Alpha of a piece that started `delay` seconds in, `elapsed` seconds into the burst.
internal fun pieceAlpha(elapsed: Float, delay: Float): Float {
    val t = elapsed - delay
    if (t <= 0f) return 0f
    return ((FLIGHT_S - t) / FADE_S).coerceIn(0f, 1f)
}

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
                delay = random.nextFloat() * MAX_DELAY_S,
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
        progress.animateTo(1f, tween((BURST_S * 1000).toInt(), easing = LinearEasing))
    }
    Canvas(modifier) {
        val elapsed = progress.value * BURST_S
        val origin = center ?: Offset(size.width / 2f, size.height * 0.3f)
        val gravity = 360.dp.toPx()
        for (piece in pieces) {
            val t = elapsed - piece.delay
            if (t <= 0f) continue
            val speed = piece.speed.dp.toPx()
            val x = origin.x + cos(piece.angle) * speed * t
            val y = origin.y + sin(piece.angle) * speed * t + 0.5f * gravity * t * t
            // Fade over the last FADE_S so the end lands quietly.
            val alpha = pieceAlpha(elapsed, piece.delay)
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
