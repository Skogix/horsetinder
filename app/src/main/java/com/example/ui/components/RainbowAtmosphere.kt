package com.example.ui.components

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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.RainbowSpectrumColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RainbowPastureBackdrop(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vip_rainbows")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbow_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Soft luminous rainbow arc sweeping across the upper pasture sky
        val arcDiameter = size.width * 1.35f
        val topLeftBase = Offset(
            x = (size.width - arcDiameter) / 2f,
            y = size.height * 0.04f + sin(phase) * 10f
        )
        val bands = RainbowSpectrumColors.take(6)
        bands.forEachIndexed { index, color ->
            val inset = index * 14f
            drawArc(
                color = color.copy(alpha = 0.14f),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(topLeftBase.x + inset, topLeftBase.y + inset),
                size = Size(arcDiameter - inset * 2f, arcDiameter - inset * 2f),
                style = Stroke(width = 13f)
            )
        }

        // Drifting shimmering unicorn stardust orbs
        for (i in 0 until 20) {
            val baseX = ((i * 173 + 31) % 100) / 100f * size.width
            val baseY = ((i * 257 + 19) % 100) / 100f * size.height
            val dx = cos(phase + i * 0.7f) * 16f
            val dy = sin(phase + i * 1.1f) * 20f
            val pulse = 0.22f + 0.25f * ((sin(phase * 2f + i) + 1f) / 2f)
            val color = RainbowSpectrumColors[i % RainbowSpectrumColors.size]
            val radius = 3.5f + (i % 4) * 2.5f
            drawCircle(
                color = color.copy(alpha = pulse),
                radius = radius,
                center = Offset(baseX + dx, baseY + dy)
            )
        }
    }
}
