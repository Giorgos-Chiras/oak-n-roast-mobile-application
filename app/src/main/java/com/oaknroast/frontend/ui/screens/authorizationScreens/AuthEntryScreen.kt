package com.oaknroast.frontend.ui.screens.authorizationScreens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.images.AppLogo
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText

@Composable
fun AuthEntryScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            AppLogo(
                modifier = Modifier.size(180.dp),
                rounded = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            TitleText(text = "Oak n' Roast")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(text = "Your Daily Fuel.")

            Spacer(modifier = Modifier.height(8.dp))

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = "Login",
                onClick = onLoginClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Register",
                onClick = onRegisterClick
            )
        }
    }
}