package com.oaknroast.frontend.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.oaknroast.frontend.ui.theme.OakBackgroundGradient
import com.oaknroast.frontend.ui.theme.BlackBackground

@Composable
fun AppBackground(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackBackground)
            .systemBarsPadding()
    ) {
        content()
    }
}

