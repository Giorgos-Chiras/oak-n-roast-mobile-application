package com.oaknroast.frontend.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.oaknroast.frontend.ui.theme.Background

@Composable
fun AppBackground(
    bottomInsetColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        content()

        if (bottomInsetColor != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(bottomInsetColor)
                    .windowInsetsBottomHeight(WindowInsets.navigationBars)
            )
        }
    }
}
