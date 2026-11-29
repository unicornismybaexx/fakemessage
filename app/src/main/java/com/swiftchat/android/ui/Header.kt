package com.swiftchat.android.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.swiftchat.android.ui.theme.GlassDark
import com.swiftchat.android.ui.theme.GlassLight
import com.swiftchat.android.ui.theme.Inter
import com.swiftchat.android.ui.theme.IosBlue
import com.swiftchat.android.ui.theme.IosBlueDark
import com.swiftchat.android.ui.theme.Label
import com.swiftchat.android.ui.theme.LabelDark
import com.swiftchat.android.ui.theme.SecondaryLabel
import com.swiftchat.android.ui.theme.SecondaryLabelDark

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingContactHeader(
    name: String,
    avatarRes: Int,
    avatar: ImageBitmap?,
    expanded: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = isSystemInDarkTheme()
    val label = if (dark) LabelDark else Label
    val secondary = if (dark) SecondaryLabelDark else SecondaryLabel
    val interaction = remember { MutableInteractionSource() }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "chevronRotation",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp),
    ) {
        ContactAvatarImage(
            avatar = avatar,
            fallbackRes = avatarRes,
            contentDescription = "Edit contact",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(64.dp)
                .shadow(elevation = 12.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onTap,
                    onLongClick = onLongPress,
                ),
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .height(28.dp)
                .liquidGlass(
                    shape = CircleShape,
                    tint = if (dark) GlassDark else GlassLight,
                    elevation = 8.dp,
                )
                .clip(CircleShape)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onTap,
                    onLongClick = onLongPress,
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    color = label,
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.1).sp,
                )
                Spacer(modifier = Modifier.width(5.dp))
                ChevronIcon(
                    tint = secondary,
                    modifier = Modifier
                        .size(width = 5.dp, height = 9.dp)
                        .rotate(chevronRotation),
                )
            }
        }
    }
}

@Composable
fun ContactMenu(
    topInset: Dp,
    contactName: String,
    sendAsBen: Boolean,
    isTyping: Boolean,
    onToggleSendAsBen: () -> Unit,
    onToggleTyping: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val offsetPx = with(LocalDensity.current) { (topInset + 96.dp).roundToPx() }
    val cardTint = if (dark) Color(0xF22C2C2E) else Color(0xF7FFFFFF)
    val divider = (if (dark) Color.White else Color.Black).copy(alpha = 0.08f)

    Popup(
        alignment = Alignment.TopCenter,
        offset = IntOffset(0, offsetPx),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .width(252.dp)
                .liquidGlass(
                    shape = RoundedCornerShape(22.dp),
                    tint = cardTint,
                    elevation = 24.dp,
                )
                .padding(vertical = 6.dp),
        ) {
            MenuRow(
                title = "Send as $contactName",
                subtitle = "Your messages arrive as $contactName",
                checked = sendAsBen,
                onToggle = onToggleSendAsBen,
            )
            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(divider),
            )
            MenuRow(
                title = "$contactName is typing",
                subtitle = "Show the typing indicator",
                checked = isTyping,
                onToggle = onToggleTyping,
            )
        }
    }
}

@Composable
private fun MenuRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val label = if (dark) LabelDark else Label
    val secondary = if (dark) SecondaryLabelDark else SecondaryLabel
    val accent = if (dark) IosBlueDark else IosBlue

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = label,
                fontFamily = Inter,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.1).sp,
            )
            Text(
                text = subtitle,
                color = secondary,
                fontFamily = Inter,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.sp,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            if (checked) {
                CheckmarkIcon(tint = accent, modifier = Modifier.size(14.dp))
            }
        }
    }
}
