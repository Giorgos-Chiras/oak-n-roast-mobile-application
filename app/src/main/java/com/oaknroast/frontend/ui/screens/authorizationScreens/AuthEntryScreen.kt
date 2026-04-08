package com.oaknroast.frontend.ui.screens.authorizationScreens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.images.OakDrinkLogo
import com.oaknroast.frontend.ui.components.images.OakOrangeText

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

            OakDrinkLogo(
                modifier = Modifier.size(180.dp),
                rounded = true
            )

            OakOrangeText(
                modifier = Modifier.size(180.dp),
                rounded = true
            )

            Spacer(modifier = Modifier.height(24.dp))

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