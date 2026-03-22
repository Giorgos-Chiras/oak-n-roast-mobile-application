package com.oaknroast.frontend

import OrderDTO
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import com.oaknroast.frontend.ui.AppScreen
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.screens.OrderDetailsScreen
import com.oaknroast.frontend.ui.screens.SplashScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.AuthEntryScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.LoginScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.OtpScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.RegisterScreen
import com.oaknroast.frontend.ui.theme.OakNRoastTheme

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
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

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OakNRoastApp() {
    AppBackground {
        var currentScreen by remember { mutableStateOf(AppScreen.Splash) }
        var pendingPhoneNumber by remember { mutableStateOf("") }
        var selectedOrder by remember { mutableStateOf<OrderDTO?>(null) }

        when (currentScreen) {
            AppScreen.Splash -> {
                SplashScreen(
                    onSplashFinished = {
                        currentScreen = AppScreen.Auth
                    }
                )
            }

            AppScreen.Auth -> {
                AuthEntryScreen(
                    onLoginClick = {
                        currentScreen = AppScreen.Login
                    },
                    onRegisterClick = {
                        currentScreen = AppScreen.Register
                    }
                )
            }

            AppScreen.Register -> {
                RegisterScreen(
                    onRegisterClick = { _, _, fullPhoneNumber ->
                        pendingPhoneNumber = fullPhoneNumber
                        currentScreen = AppScreen.Otp
                    },
                    onBackToLogin = {
                        currentScreen = AppScreen.Auth
                    }
                )
            }

            AppScreen.Otp -> {
                OtpScreen(
                    phoneNumber = pendingPhoneNumber,
                    onLoginSuccess = {
                        currentScreen = AppScreen.Main
                    },
                    onBackToLogin = {
                        currentScreen = AppScreen.Auth
                    }
                )
            }

            AppScreen.Login -> {
                LoginScreen(
                    onLoginClick = { fullPhoneNumber ->
                        pendingPhoneNumber = fullPhoneNumber
                        currentScreen = AppScreen.Otp
                    },
                    onBackClick = {
                        currentScreen = AppScreen.Auth
                    }
                )
            }

            AppScreen.Main -> {
                MainScreen(
                    onViewOrderDetails = { order ->
                        selectedOrder = order
                        currentScreen = AppScreen.OrderDetails
                    }
                )
            }

            AppScreen.OrderDetails -> {
                selectedOrder?.let { order ->
                    OrderDetailsScreen(
                        order = order,
                        onBackClick = {
                            currentScreen = AppScreen.Main
                        }
                    )
                } ?: run {
                    currentScreen = AppScreen.Main
                }
            }
        }
    }
}