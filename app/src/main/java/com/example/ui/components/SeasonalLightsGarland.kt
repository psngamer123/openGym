package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * Festive string lights header garland inspired by openGym's seasonal "The Christmas One" theme.
 * Controlled via Settings -> Modules -> Seasonal Themes.
 */
@Composable
fun SeasonalLightsGarland(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "seasonal_lights")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lights_phase"
    )

    val bulbColors = listOf(
        Color(0xFFEF4444), // warm festive red
        Color(0xFFF59E0B), // golden amber
        Color(0xFF22C55E), // pine green
        Color(0xFF38BDF8), // winter ice blue
        Color(0xFFA3E635), // openGym lime sparkle
        Color(0xFFEC4899)  // berry pink
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val w = size.width
        val h = size.height
        val bulbCount = 12
        val cordPath = Path().apply {
            moveTo(0f, h * 0.24f)
            val segments = 3
            val segW = w / segments
            for (s in 0 until segments) {
                val x1 = s * segW
                val x2 = (s + 1) * segW
                quadraticTo(
                    (x1 + x2) / 2f,
                    h * 0.65f,
                    x2,
                    h * 0.24f
                )
            }
        }
        drawPath(
            path = cordPath,
            color = Color(0xFF374151).copy(alpha = 0.85f),
            style = Stroke(width = 1.6.dp.toPx())
        )

        for (i in 0 until bulbCount) {
            val t = (i + 0.5f) / bulbCount
            val x = w * t
            val localSeg = (t * 3f) % 1f
            val sag = 4f * localSeg * (1f - localSeg)
            val y = h * (0.24f + 0.28f * sag)
            val baseColor = bulbColors[i % bulbColors.size]
            val twinkle = 0.55f + 0.45f * sin(phase + i * 0.9f)

            // Soft radial bulb halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        baseColor.copy(alpha = 0.52f * twinkle),
                        Color.Transparent
                    ),
                    center = Offset(x, y + 4.dp.toPx()),
                    radius = 11.dp.toPx()
                ),
                radius = 11.dp.toPx(),
                center = Offset(x, y + 4.dp.toPx())
            )
            // Bulb socket
            drawCircle(
                color = Color(0xFF4B5563),
                radius = 1.6.dp.toPx(),
                center = Offset(x, y + 1.dp.toPx())
            )
            // Glowing filament bulb
            drawCircle(
                color = baseColor.copy(alpha = (0.72f + 0.28f * twinkle).coerceIn(0f, 1f)),
                radius = 3.2.dp.toPx(),
                center = Offset(x, y + 4.2.dp.toPx())
            )
        }
    }
}
