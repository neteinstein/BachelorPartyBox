package org.neteinstein.bachelorpartybox.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.core.designsystem.theme.WorldColors
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Slow, looping backdrop for a world's night surface (see [WorldColors.night]): the accent as a
 * glow in the corners, then soft bar lights and two interlinked rings (in person), or a twinkling
 * dot grid and an arc (digital).
 */
@Composable
fun WorldDecoration(
    world: World,
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
) {
    val colors = BachelorPartyBoxTheme.world(world)
    val transition = rememberInfiniteTransition(label = "decoration")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
    Canvas(modifier.fillMaxSize()) {
        if (size.minDimension <= 0f) return@Canvas
        drawGlow(colors, intensity)
        when (world) {
            World.IN_PERSON -> drawLights(t, colors, intensity)
            World.DIGITAL -> drawGrid(t, colors, intensity)
        }
    }
}

private fun wave(
    t: Float,
    offset: Float,
): Float = sin((t + offset) * 2f * PI.toFloat())

private fun DrawScope.drawGlow(
    colors: WorldColors,
    intensity: Float,
) {
    val r = size.minDimension
    drawRect(
        Brush.radialGradient(
            listOf(colors.start.copy(alpha = 0.55f * intensity), Color.Transparent),
            center = Offset(size.width * 0.9f, size.height * 0.12f),
            radius = r * 0.75f,
        ),
    )
    drawRect(
        Brush.radialGradient(
            listOf(colors.end.copy(alpha = 0.35f * intensity), Color.Transparent),
            center = Offset(size.width, size.height),
            radius = r * 0.7f,
        ),
    )
}

/** A light out of focus: a disc that fades out towards its edge. */
private fun DrawScope.drawBokeh(
    color: Color,
    alpha: Float,
    center: Offset,
    radius: Float,
) {
    drawCircle(
        Brush.radialGradient(
            listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.7f), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

// x, y (fractions of the size), radius (fraction of the smaller side), alpha
private val Lights =
    listOf(
        floatArrayOf(0.78f, 0.21f, 0.075f, 0.22f),
        floatArrayOf(0.93f, 0.46f, 0.04f, 0.2f),
        floatArrayOf(0.64f, 0.40f, 0.027f, 0.25f),
        floatArrayOf(0.85f, 0.70f, 0.055f, 0.14f),
        floatArrayOf(0.56f, 0.17f, 0.02f, 0.25f),
    )

private fun DrawScope.drawLights(
    t: Float,
    colors: WorldColors,
    intensity: Float,
) {
    val m = size.minDimension
    Lights.forEachIndexed { i, (x, y, r, a) ->
        val radius = m * r
        val center = Offset(size.width * x, size.height * y + wave(t, i * 0.23f) * radius * 0.5f)
        drawBokeh(colors.highlight, a * (0.75f + 0.25f * wave(t, i * 0.37f + 0.1f)) * intensity, center, radius)
    }
    // Two interlinked rings, half off the right edge.
    val ring = colors.highlight.copy(alpha = 0.22f * intensity)
    val stroke = Stroke(width = 1.5.dp.toPx())
    val rr = m * 0.21f
    val sway = wave(t, 0f) * 2.dp.toPx()
    drawCircle(ring, rr, Offset(size.width * 0.855f, size.height * 0.44f + sway), style = stroke)
    drawCircle(ring, rr, Offset(size.width * 0.855f + rr * 0.78f, size.height * 0.44f + rr * 0.55f - sway), style = stroke)
}

private fun DrawScope.drawGrid(
    t: Float,
    colors: WorldColors,
    intensity: Float,
) {
    val m = size.minDimension
    val step = m * 0.073f
    val columns = min(10, (size.width * 0.46f / step).toInt())
    val rows = (size.height / step).toInt() + 1
    val dot = 2.dp.toPx()
    for (c in 0 until columns) {
        for (r in 0 until rows) {
            val twinkle = (wave(t, (c * 7 + r * 3) * 0.061f) + 1f) / 2f
            drawCircle(
                Color.White.copy(alpha = (0.05f + 0.07f * twinkle) * intensity),
                radius = dot,
                center = Offset(size.width - (c + 0.5f) * step, step * (r + 0.6f)),
            )
        }
    }
    drawBokeh(colors.highlight, 0.18f * intensity, Offset(size.width * 0.8f, size.height * (0.23f + 0.03f * wave(t, 0.2f))), m * 0.06f)
    drawBokeh(colors.highlight, 0.2f * intensity, Offset(size.width * 0.65f, size.height * (0.6f + 0.03f * wave(t, 0.6f))), m * 0.03f)
    drawCircle(
        colors.glow.copy(alpha = 0.5f * intensity),
        radius = m * 0.3f,
        center = Offset(size.width * 0.9f, size.height * 0.18f),
        style = Stroke(width = 1.5.dp.toPx()),
    )
}
