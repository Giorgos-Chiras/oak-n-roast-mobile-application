package com.oaknroast.frontend.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.material3.Typography

private val OakColorScheme = darkColorScheme(
    primary = OakOrange,
    secondary = OakOrangeDark,
    tertiary = OakOrangeLight,

    background = BlackPrimary,
    surface = BlackSecondary,

    onPrimary = WhitePrimary,
    onSecondary = WhitePrimary,
    onTertiary = WhitePrimary,

    onBackground = WhitePrimary,
    onSurface = WhitePrimary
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