package com.swiftchat.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun ChevronIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 1.7.dp.toPx()
        val path = Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.1f)
            lineTo(size.width * 0.82f, size.height * 0.5f)
            lineTo(size.width * 0.12f, size.height * 0.9f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun MicrophoneIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 1.5.dp.toPx()
        val capsuleWidth = size.width * 0.36f
        drawRoundRect(
            color = tint,
            topLeft = Offset((size.width - capsuleWidth) / 2f, size.height * 0.06f),
            size = Size(capsuleWidth, size.height * 0.46f),
            cornerRadius = CornerRadius(capsuleWidth / 2f),
            style = Stroke(width = stroke),
        )
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.18f, size.height * 0.30f),
            size = Size(size.width * 0.64f, size.height * 0.42f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawLine(
            color = tint,
            start = Offset(size.width / 2f, size.height * 0.72f),
            end = Offset(size.width / 2f, size.height * 0.9f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.28f, size.height * 0.9f),
            end = Offset(size.width * 0.72f, size.height * 0.9f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun UpArrowIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width / 2f, size.height * 0.88f),
            end = Offset(size.width / 2f, size.height * 0.14f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.18f, size.height * 0.44f),
            end = Offset(size.width / 2f, size.height * 0.14f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.82f, size.height * 0.44f),
            end = Offset(size.width / 2f, size.height * 0.14f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun CameraIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 1.4.dp.toPx()
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.08f, size.height * 0.32f),
            size = Size(size.width * 0.84f, size.height * 0.54f),
            cornerRadius = CornerRadius(size.height * 0.12f),
            style = Stroke(width = stroke),
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.31f, size.height * 0.2f),
            size = Size(size.width * 0.38f, size.height * 0.16f),
            cornerRadius = CornerRadius(size.height * 0.05f),
            style = Stroke(width = stroke),
        )
        drawCircle(
            color = tint,
            radius = size.width * 0.16f,
            center = Offset(size.width / 2f, size.height * 0.6f),
            style = Stroke(width = stroke),
        )
    }
}

@Composable
fun CheckmarkIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 1.8.dp.toPx()
        val path = Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.54f)
            lineTo(size.width * 0.4f, size.height * 0.82f)
            lineTo(size.width * 0.9f, size.height * 0.2f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
