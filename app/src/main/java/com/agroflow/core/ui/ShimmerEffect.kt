package com.agroflow.core.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draw-phase Liquid Glass shimmer effect in cool botanical emerald-mist tones.
 * Zero recompositions per frame and zero onGloballyPositioned relayout passes.
 */
fun Modifier.shimmerEffect(cornerRadius: Dp = 18.dp): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "liquid_glass_shimmer")
    val progress by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )

    drawBehind {
        val w = size.width
        val h = size.height
        val startX = progress * w
        val radiusPx = cornerRadius.toPx()

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0x99E1F4EB),
                    Color(0xEBFFFFFF),
                    Color(0x99D1FAE5)
                ),
                start = Offset(startX, 0f),
                end = Offset(startX + w * 0.75f, h)
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
    }
}
