package com.oaknroast.frontend.ui.screens.authorizationScreens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.images.OakDrinkLogo
import com.oaknroast.frontend.ui.components.images.OakOrangeText
import com.oaknroast.frontend.ui.theme.Background

@Composable
fun AuthEntryScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.8f))

            OakDrinkLogo(
                modifier = Modifier.size(160.dp),
                rounded = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OakOrangeText(
                modifier = Modifier
                    .width(220.dp)
                    .height(120.dp),
                rounded = true
            )

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = "Login",
                    onClick = onLoginClick
                )

                SecondaryButton(
                    text = "Register",
                    onClick = onRegisterClick
                )
            }
        }
    }
}