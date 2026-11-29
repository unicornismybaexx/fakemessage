package com.swiftchat.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swiftchat.android.ChatMessage
import com.swiftchat.android.Sender
import com.swiftchat.android.ui.theme.IncomingBubble
import com.swiftchat.android.ui.theme.IncomingBubbleDark
import com.swiftchat.android.ui.theme.Inter
import com.swiftchat.android.ui.theme.IosBlue
import com.swiftchat.android.ui.theme.IosBlueDark
import com.swiftchat.android.ui.theme.SecondaryLabel
import com.swiftchat.android.ui.theme.SecondaryLabelDark

private val RevealDistance = 68.dp

@Composable
fun MessageRow(
    message: ChatMessage,
    timeLabel: String,
    showTail: Boolean,
    receipt: String?,
    revealed: Boolean,
    onRevealedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = isSystemInDarkTheme()
    val isFromMe = message.sender == Sender.ME
    val secondary = if (dark) SecondaryLabelDark else SecondaryLabel
    val density = LocalDensity.current
    val revealPx = with(density) { RevealDistance.toPx() }

    var dragPx by remember(message.id) { mutableStateOf(0f) }
    val base by animateFloatAsState(
        targetValue = if (revealed) -revealPx else 0f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 520f),
        label = "timestampReveal",
    )
    val offsetPx = base + dragPx
    val revealFraction = (-offsetPx / revealPx).coerceIn(0f, 1f)

    val revealGesture = Modifier.pointerInput(message.id, revealed) {
        detectHorizontalDragGestures(
            onHorizontalDrag = { change, dragAmount ->
                change.consume()
                dragPx = (dragPx + dragAmount).coerceIn(-revealPx, revealPx)
            },
            onDragEnd = {
                onRevealedChange(base + dragPx < -revealPx * 0.34f)
                dragPx = 0f
            },
            onDragCancel = { dragPx = 0f },
        )
    }

    Box(modifier.fillMaxWidth()) {
        Text(
            text = timeLabel,
            color = secondary.copy(alpha = revealFraction),
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .graphicsLayer { translationX = offsetPx },
            horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start,
        ) {
            Column(horizontalAlignment = if (isFromMe) Alignment.End else Alignment.Start) {
                IMessageBubble(
                    text = message.text,
                    isFromMe = isFromMe,
                    showTail = showTail,
                    modifier = revealGesture,
                )

                if (receipt != null) {
                    Text(
                        text = receipt,
                        color = secondary,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.sp,
                        modifier = Modifier.padding(top = 3.dp, end = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun IMessageBubble(
    text: String,
    isFromMe: Boolean,
    showTail: Boolean,
    modifier: Modifier = Modifier,
) {
    val dark = isSystemInDarkTheme()
    val background = when {
        isFromMe && dark -> IosBlueDark
        isFromMe -> IosBlue
        dark -> IncomingBubbleDark
        else -> IncomingBubble
    }
    val foreground = if (isFromMe) Color.White else if (dark) Color.White else Color.Black

    Box(
        modifier = modifier
            .widthIn(max = 288.dp)
            .background(color = background, shape = MessageBubbleShape(isFromMe = isFromMe, hasTail = showTail))
            .padding(
                start = if (!isFromMe && showTail) 19.dp else 13.dp,
                end = if (isFromMe && showTail) 19.dp else 13.dp,
                top = 7.dp,
                bottom = 7.dp,
            ),
    ) {
        Text(
            text = text,
            color = foreground,
            fontFamily = Inter,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = (-0.25).sp,
        )
    }
}

@Composable
fun TypingRow(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val tint = if (dark) IncomingBubbleDark.copy(alpha = 0.92f) else IncomingBubble.copy(alpha = 0.92f)
    val dot = if (dark) SecondaryLabelDark else SecondaryLabel

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .liquidGlass(
                    shape = MessageBubbleShape(isFromMe = false, hasTail = false),
                    tint = tint,
                    elevation = 4.dp,
                )
                .padding(horizontal = 16.dp, vertical = 15.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { index ->
                    TypingDot(index = index, color = dot)
                }
            }
        }
    }
}
