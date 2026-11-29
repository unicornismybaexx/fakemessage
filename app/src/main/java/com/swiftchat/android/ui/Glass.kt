package com.swiftchat.android.ui

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The iOS 26 Liquid Glass look: a translucent tinted pane, a bright specular
 * rim that catches the light along the top edge, a softer inner highlight and
 * a floating shadow. The translucent layers let the background read through
 * the surface the way a frosted material does.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color,
    borderWidth: Dp = 0.8.dp,
    elevation: Dp = 12.dp,
): Modifier = shadow(elevation, shape, clip = false)
    .clip(shape)
    .background(
        Brush.verticalGradient(
            0f to tint.copy(alpha = (tint.alpha * 0.96f).coerceIn(0f, 1f)),
            0.5f to tint,
            1f to tint.copy(alpha = (tint.alpha * 0.9f).coerceIn(0f, 1f)),
        ),
    )
    .drawWithContent {
        drawContent()
        val outline = shape.createOutline(size, layoutDirection, this)
        drawOutline(
            outline = outline,
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.78f),
                0.35f to Color.White.copy(alpha = 0.14f),
                0.75f to Color.White.copy(alpha = 0.10f),
                1f to Color.White.copy(alpha = 0.38f),
            ),
            style = Stroke(width = borderWidth.toPx()),
        )
        drawOutline(
            outline = outline,
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.4f),
                0.3f to Color.Transparent,
            ),
            style = Stroke(width = (borderWidth * 2.2f).toPx()),
        )
    }
