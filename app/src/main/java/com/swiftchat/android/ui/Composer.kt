package com.swiftchat.android.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swiftchat.android.ui.theme.GlassDarkSoft
import com.swiftchat.android.ui.theme.GlassLight
import com.swiftchat.android.ui.theme.Inter
import com.swiftchat.android.ui.theme.IosBlue
import com.swiftchat.android.ui.theme.IosBlueDark
import com.swiftchat.android.ui.theme.Label
import com.swiftchat.android.ui.theme.LabelDark
import com.swiftchat.android.ui.theme.SecondaryLabel
import com.swiftchat.android.ui.theme.SecondaryLabelDark

@Composable
fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = isSystemInDarkTheme()
    val hasText = value.isNotBlank()
    val label = if (dark) LabelDark else Label
    val secondary = if (dark) SecondaryLabelDark else SecondaryLabel
    val accent = if (dark) IosBlueDark else IosBlue
    val glassTint = if (dark) GlassDarkSoft else GlassLight
    val sendProgress by animateFloatAsState(
        targetValue = if (hasText) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "sendButtonScale",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .liquidGlass(shape = CircleShape, tint = glassTint, elevation = 16.dp)
            .padding(start = 18.dp, end = 6.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 10.dp),
            textStyle = TextStyle(
                fontFamily = Inter,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.2).sp,
                color = label,
            ),
            cursorBrush = SolidColor(accent),
            maxLines = 5,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (hasText) onSend() }),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = "Message",
                            color = secondary,
                            fontFamily = Inter,
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            letterSpacing = (-0.2).sp,
                        )
                    }
                    innerTextField()
                }
            },
        )

        Spacer(modifier = Modifier.width(4.dp))

        Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
            MicrophoneIcon(
                tint = secondary,
                modifier = Modifier
                    .size(width = 17.dp, height = 21.dp)
                    .graphicsLayer {
                        val visibility = (1f - sendProgress).coerceIn(0f, 1f)
                        alpha = visibility
                        scaleX = 0.8f + 0.2f * visibility
                        scaleY = 0.8f + 0.2f * visibility
                    },
            )

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .graphicsLayer {
                        scaleX = sendProgress
                        scaleY = sendProgress
                        alpha = sendProgress.coerceIn(0f, 1f)
                    }
                    .clip(CircleShape)
                    .background(accent)
                    .clickable(enabled = hasText) { onSend() },
                contentAlignment = Alignment.Center,
            ) {
                UpArrowIcon(tint = Color.White, modifier = Modifier.size(width = 13.dp, height = 15.dp))
            }
        }
    }
}
