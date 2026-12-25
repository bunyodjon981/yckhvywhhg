package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val RayAnglesDeg = floatArrayOf(
    0f, 30f, 59f, 91f, 121f, 150f,
    180f, 211f, 240f, 270f, 301f, 331f
)
private val RayLengths = floatArrayOf(
    0.92f, 0.78f, 0.96f, 0.84f, 0.94f, 0.76f,
    0.95f, 0.80f, 0.93f, 0.82f, 0.96f, 0.79f
)

private val AlderThinkingPhrases = listOf(
    "Alder tahlil qilmoqda…",
    "G'oyalarni jamlayapti…",
    "Javobni sayqallayapti…"
)

@Composable
fun ClaudeSparkLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    isAnimating: Boolean = false,
    showGlow: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "alder_spark")
    val rotation by if (isAnimating) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "alder_spark_rotation"
        )
    } else {
        rememberConst(0f)
    }

    val pulse by if (isAnimating) {
        infiniteTransition.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alder_spark_pulse"
        )
    } else {
        rememberConst(1f)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (showGlow || isAnimating) {
            Canvas(
                modifier = Modifier
                    .size(size * 1.5f)
                    .scale(pulse)
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = if (isAnimating) 0.28f else 0.14f),
                            color.copy(alpha = 0f)
                        )
                    )
                )
            }
        }

        Canvas(
            modifier = Modifier
                .size(size)
                .scale(pulse)
        ) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val maxRadius = this.size.minDimension / 2f
            val strokeWidth = maxRadius * 0.19f
            val centerRadius = maxRadius * 0.24f

            rotate(degrees = rotation, pivot = center) {
                drawCircle(color = color, radius = centerRadius, center = center)
                for (i in RayAnglesDeg.indices) {
                    val rad = (RayAnglesDeg[i] * PI / 180.0).toFloat()
                    val length = maxRadius * RayLengths[i]
                    val start = Offset(
                        x = center.x + cos(rad) * (centerRadius * 0.35f),
                        y = center.y + sin(rad) * (centerRadius * 0.35f)
                    )
                    val end = Offset(
                        x = center.x + cos(rad) * length,
                        y = center.y + sin(rad) * length
                    )
                    drawLine(
                        color = color,
                        start = start,
                        end = end,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberConst(value: Float): androidx.compose.runtime.State<Float> {
    return androidx.compose.runtime.rememberUpdatedState(value)
}

/**
 * Unique Alder agent orbital thinking animation:
 * rotating orbital ring with 3 pulsing nodes + morphing core spark + cycling status phrases.
 */
@Composable
fun ClaudeThinkingIndicator(
    text: String? = null,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
    val infiniteTransition = rememberInfiniteTransition(label = "alder_orbital")

    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val wave by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    var phraseIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(text) {
        if (text == null) {
            while (true) {
                delay(1800)
                phraseIdx = (phraseIdx + 1) % AlderThinkingPhrases.size
            }
        }
    }
    val displayPhrase = text ?: AlderThinkingPhrases[phraseIdx]

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(28.dp)) {
                val r = this.size.minDimension / 2f - 2.dp.toPx()
                val c = Offset(this.size.width / 2f, this.size.height / 2f)
                drawCircle(
                    color = secondary,
                    radius = r * (0.85f + wave * 0.15f),
                    center = c,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                for (i in 0 until 3) {
                    val angle = (orbitAngle + i * 120f) * PI / 180.0
                    val dotPos = Offset(
                        x = c.x + (cos(angle) * r).toFloat(),
                        y = c.y + (sin(angle) * r).toFloat()
                    )
                    val dotSize = if (i == 0) 3.2.dp.toPx() else 2.2.dp.toPx()
                    drawCircle(
                        color = primary.copy(alpha = if (i == 0) 1f else 0.65f),
                        radius = dotSize,
                        center = dotPos
                    )
                }
            }
            ClaudeSparkLogo(size = 13.dp, isAnimating = true)
        }

        AnimatedContent(
            targetState = displayPhrase,
            transitionSpec = {
                fadeIn(tween(240)) togetherWith fadeOut(tween(180))
            },
            label = "alder_thinking_phrase"
        ) { phrase ->
            Text(
                text = phrase,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alpha(0.6f + wave * 0.4f)
            )
        }
    }
}

@Composable
fun ClaudeStreamingDot(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "stream_dot")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )
    Box(
        modifier = modifier
            .size(9.dp)
            .alpha(alpha)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
    )
}
