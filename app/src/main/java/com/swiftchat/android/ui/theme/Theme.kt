package com.swiftchat.android.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightScheme = lightColorScheme(
    primary = IosBlue,
    onPrimary = Color.White,
    background = ChatBackground,
    onBackground = Label,
    surface = ChatBackground,
    onSurface = Label,
    surfaceVariant = IncomingBubble,
    onSurfaceVariant = Label,
    outline = SecondaryLabel,
)

private val DarkScheme = darkColorScheme(
    primary = IosBlueDark,
    onPrimary = Color.White,
    background = ChatBackgroundDark,
    onBackground = LabelDark,
    surface = ChatBackgroundDark,
    onSurface = LabelDark,
    surfaceVariant = IncomingBubbleDark,
    onSurfaceVariant = LabelDark,
    outline = SecondaryLabelDark,
)

@Composable
fun SwiftChatTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = SwiftChatTypography,
        content = content,
    )
}
