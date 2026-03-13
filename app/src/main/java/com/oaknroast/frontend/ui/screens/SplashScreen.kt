package com.oaknroast.frontend.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.BodyText
import com.oaknroast.frontend.ui.components.AppLogo
import com.oaknroast.frontend.ui.components.TitleText
import androidx.compose.material3.MaterialTheme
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
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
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
                text = "Oak N Roast",
                modifier = Modifier.alpha(alpha)
            )

            BodyText(
                text = "Crafted coffee, delivered warm",
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}