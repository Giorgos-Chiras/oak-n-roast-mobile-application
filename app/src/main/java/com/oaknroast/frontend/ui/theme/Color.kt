package com.oaknroast.frontend.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color



// Brand Orange
val OakOrange = Color(0xFFDE6D45)
val OakOrangeDark = Color(0xFFE56700)
val OakOrangeLight = Color(0xFFFFA040)


val OakBackgroundGradient = Brush.linearGradient(
    colors = listOf(
        OakOrangeLight,
        OakOrange,
        OakOrangeDark
    )
)


// Black Theme
val Background = Color(0xFF0A0A0A)

val BlackPrimary = Color(0xFF0A0A0A)
val BlackSecondary = Color(0xFF1A1A1A)
val BlackSurface = Color(0xFF222222)

// Whites
val WhitePrimary = Color(0xFFFFFFFF)
val WhiteSecondary = Color(0xFFE6E6E6)

// Optional accents
val GrayText = Color(0xFFB0B0B0)
val DividerDark = Color(0xFF2A2A2A)


val MenuItemGridColor = Color(0xFFDE6D45)
val CategoryFilterRowColor = Color(0xFFDE6D45)
