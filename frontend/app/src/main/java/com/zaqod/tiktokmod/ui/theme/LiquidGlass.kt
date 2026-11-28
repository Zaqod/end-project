package com.zaqod.tiktokmod.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Модификатор Liquid Glass: полупрозрачный градиент, мягкий блик на верхней границе и тень.
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(20.dp),
    tint: Color = GlassBg,
    borderColor: Color = GlassBorder,
    glowColor: Color = Color.Transparent,
    elevation: Dp = 12.dp
): Modifier = this
    .shadow(elevation = elevation, shape = shape, ambientColor = glowColor, spotColor = glowColor)
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = (tint.alpha + 0.14f).coerceAtMost(0.95f)),
                tint
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                if (borderColor == GlassBorder) GlassHighlight else borderColor,
                borderColor.copy(alpha = 0.08f)
            )
        ),
        shape = shape
    )

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    tint: Color = GlassBg,
    borderColor: Color = GlassBorder,
    glowColor: Color = Color.Transparent,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.liquidGlass(
            shape = shape,
            tint = tint,
            borderColor = borderColor,
            glowColor = glowColor
        ),
        content = content
    )
}
