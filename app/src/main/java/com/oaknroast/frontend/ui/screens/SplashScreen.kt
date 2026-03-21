package com.oaknroast.frontend.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.images.AppLogo
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.TitleText
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    var animationTarget by remember { mutableFloatStateOf(0.8f) }

    val scale by animateFloatAsState(
        targetValue = animationTarget,
        animationSpec = tween(
            durationMillis = 900,
            easing = FastOutSlowInEasing
        ),
        label = "splash_scale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (animationTarget > 0.8f) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        animationTarget = 1f
        delay(1800)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppLogo(
                modifier = Modifier.size(170.dp),
                alpha = alpha,
                scale = scale
            )

            TitleText(
                text = "Oak n' Roast",
                modifier = Modifier.alpha(alpha)
            )

            BodyText(
                text = "Blessed, Stressed, Coffee obsessed",
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}