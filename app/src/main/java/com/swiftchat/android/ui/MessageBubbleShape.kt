package com.swiftchat.android.ui

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * An iMessage bubble: a continuously rounded body whose bottom corner on the
 * sender's side is replaced by the curved tail, so a run of messages only
 * grows a tail on its last bubble.
 */
class MessageBubbleShape(
    private val isFromMe: Boolean,
    private val hasTail: Boolean,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val width = size.width
        val height = size.height
        val tailWidth = with(density) { if (hasTail) TAIL_WIDTH.toPx() else 0f }
        val bodyWidth = (width - tailWidth).coerceAtLeast(0f)
        val radius = min(with(density) { CORNER_RADIUS.toPx() }, min(bodyWidth, height) / 2f)
        val shoulder = with(density) { 3.dp.toPx() }
        val innerCurve = with(density) { 12.dp.toPx() }
        val curl = with(density) { 5.dp.toPx() }

        // Laid out as a right-tail bubble, then mirrored for incoming messages.
        fun x(value: Float): Float = if (isFromMe) value else width - value

        val bodyEnd = bodyWidth
        val path = Path().apply {
            moveTo(x(radius), 0f)
            lineTo(x(bodyEnd - radius), 0f)
            quadraticBezierTo(x(bodyEnd), 0f, x(bodyEnd), radius)
            lineTo(x(bodyEnd), height - radius)

            if (hasTail) {
                // Outer edge of the tail flares to the tip at the bottom corner.
                cubicTo(
                    x(bodyEnd),
                    height - shoulder,
                    x(bodyEnd + tailWidth * 0.62f),
                    height - shoulder * 0.4f,
                    x(bodyEnd + tailWidth),
                    height,
                )
                // The concave inner curve tucks back under the bubble.
                cubicTo(
                    x(bodyEnd - 1.5f),
                    height - shoulder * 0.5f,
                    x(bodyEnd - curl),
                    height,
                    x(bodyEnd - innerCurve),
                    height,
                )
                lineTo(x(radius), height)
            } else {
                lineTo(x(bodyEnd), height - radius)
                quadraticBezierTo(x(bodyEnd), height, x(bodyEnd - radius), height)
                lineTo(x(radius), height)
            }

            quadraticBezierTo(x(0f), height, x(0f), height - radius)
            lineTo(x(0f), radius)
            quadraticBezierTo(x(0f), 0f, x(radius), 0f)
            close()
        }

        return Outline.Generic(path)
    }

    private companion object {
        val TAIL_WIDTH = 6.dp
        val CORNER_RADIUS = 18.dp
    }
}
