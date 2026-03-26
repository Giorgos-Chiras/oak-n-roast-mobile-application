package com.oaknroast.frontend.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val OakColorScheme = lightColorScheme(
    primary = OakOrange,
    secondary = OakOrangeDark,
    tertiary = OakOrangeLight,

    background = Background,
    surface = SurfaceWhite,
    surfaceVariant = SurfaceLight,

    onPrimary = TextOnPrimary,
    onSecondary = TextOnPrimary,
    onTertiary = TextOnPrimary,

    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,

    outline = BorderLight,
    outlineVariant = DividerLight,

    error = ErrorText,
    onError = WhitePrimary,
    errorContainer = ErrorBackground,
    onErrorContainer = ErrorText
)

@Composable
fun OakNRoastTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OakColorScheme,
        typography = Typography,
        content = content
    )
}