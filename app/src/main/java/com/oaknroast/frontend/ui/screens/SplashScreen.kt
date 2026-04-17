package com.oaknroast.frontend.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.images.AppLogo
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextSecondary
import com.oaknroast.frontend.viewmodel.splash.SplashUiState
@Composable
fun SplashScreen(
    uiState: SplashUiState,
    onRetry: () -> Unit,
    suppressErrorDialog: Boolean = false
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
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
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

    if (uiState is SplashUiState.Error && !suppressErrorDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                TitleText(
                    text = "Connection Error",
                    color = OakOrange
                )
            },
            text = {
                SubtitleText(
                    text = uiState.message,
                    color = TextSecondary
                )
            },
            confirmButton = {
                PrimaryButton(
                    text = "Retry",
                    onClick = onRetry
                )
            },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }
}