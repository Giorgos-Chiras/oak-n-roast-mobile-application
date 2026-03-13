package com.oaknroast.frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.oaknroast.frontend.ui.screens.authorizationScreens.AuthEntryScreen
import com.oaknroast.frontend.ui.screens.SplashScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.OtpScreen
import com.oaknroast.frontend.ui.theme.OakNRoastTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            OakNRoastTheme {
                OakNRoastApp()
            }
        }
    }
}

@Composable
fun OakNRoastApp() {

    var currentScreen by remember { mutableStateOf("splash") }

    when (currentScreen) {

        "splash" -> {
            SplashScreen(
                onSplashFinished = {
                    currentScreen = "auth"
                }
            )
        }

        "auth" -> {
            AuthEntryScreen(
                onLoginClick = {
                    currentScreen = "otp"
                },
                onRegisterClick = {
                }
            )
        }

        "otp" -> {
            OtpScreen(
                onLoginSuccess = {
                }
            )
        }
    }
}