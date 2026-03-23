package com.oaknroast.frontend

import OrderDTO
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.oaknroast.frontend.remote.RetrofitClient
import com.oaknroast.frontend.remote.SessionManager
import com.oaknroast.frontend.remote.apiservices.AuthApiService
import com.oaknroast.frontend.remote.apiservices.CustomizationApiService
import com.oaknroast.frontend.remote.apiservices.MenuItemApiService
import com.oaknroast.frontend.remote.apiservices.NotificationApiService
import com.oaknroast.frontend.remote.apiservices.OrderApiService
import com.oaknroast.frontend.repository.AuthRepository
import com.oaknroast.frontend.repository.CustomizationRepository
import com.oaknroast.frontend.repository.MenuItemRepository
import com.oaknroast.frontend.repository.NotificationRepository
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.ui.AppScreen
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.screens.OrderDetailsScreen
import com.oaknroast.frontend.ui.screens.SplashScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.AuthEntryScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.AuthUiState
import com.oaknroast.frontend.ui.screens.authorizationScreens.AuthViewModel
import com.oaknroast.frontend.ui.screens.authorizationScreens.LoginScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.OtpScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.RegisterScreen
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.ui.screens.checkout.CheckoutViewModel
import com.oaknroast.frontend.ui.screens.menu.MenuViewModel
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
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val retrofit = remember { RetrofitClient.create(context) }

    val authApi = remember { retrofit.create(AuthApiService::class.java) }
    val orderApi = remember { retrofit.create(OrderApiService::class.java) }
    val notificationApi = remember { retrofit.create(NotificationApiService::class.java) }
    val menuItemApi = remember { retrofit.create(MenuItemApiService::class.java) }
    val customizationApi = remember { retrofit.create(CustomizationApiService::class.java) }

    val authRepository = remember { AuthRepository(authApi) }
    val orderRepository = remember { OrderRepository(orderApi) }
    val notificationRepository = remember { NotificationRepository(notificationApi) }
    val menuRepository = remember { MenuItemRepository(menuItemApi) }
    val customizationRepository = remember { CustomizationRepository(customizationApi) }

    val authViewModel = remember {
        AuthViewModel(
            repository = authRepository,
            notificationRepository = notificationRepository,
            sessionManager = sessionManager
        )
    }

    val checkoutViewModel = remember {
        CheckoutViewModel(orderRepository)
    }

    val activeOrderViewModel = remember {
        ActiveOrderViewModel(orderRepository)
    }

    val menuViewModel = remember {
        MenuViewModel(
            menuRepository = menuRepository,
            customizationRepository = customizationRepository
        )
    }

    val authState = authViewModel.uiState

    val authErrorMessage = when (val state = authState) {
        is AuthUiState.Error -> state.message
        else -> null
    }

    val authLoading = authState is AuthUiState.Loading

    var pendingName by remember { mutableStateOf("") }
    var pendingEmail by remember { mutableStateOf("") }
    var isRegisterFlow by remember { mutableStateOf(false) }

    AppBackground {
        var currentScreen by remember { mutableStateOf(AppScreen.Splash) }
        var pendingPhoneNumber by remember { mutableStateOf("") }
        var selectedOrder by remember { mutableStateOf<OrderDTO?>(null) }

        LaunchedEffect(authState) {
            if (authState is AuthUiState.Success) {
                currentScreen = AppScreen.Main
            }
        }

        when (currentScreen) {
            AppScreen.Splash -> {
                SplashScreen(
                    onSplashFinished = {
                        authViewModel.validateSavedSession(
                            onValid = {
                                currentScreen = AppScreen.Main
                            },
                            onInvalid = {
                                currentScreen = AppScreen.Auth
                            }
                        )
                    }
                )
            }

            AppScreen.Auth -> {
                AuthEntryScreen(
                    onLoginClick = {
                        authViewModel.clearState()
                        currentScreen = AppScreen.Login
                    },
                    onRegisterClick = {
                        authViewModel.clearState()
                        currentScreen = AppScreen.Register
                    }
                )
            }

            AppScreen.Register -> {
                RegisterScreen(
                    onRegisterClick = { name, email, fullPhoneNumber ->
                        pendingPhoneNumber = fullPhoneNumber
                        pendingName = name
                        pendingEmail = email
                        isRegisterFlow = true

                        authViewModel.checkRegister(
                            fullName = name,
                            email = email,
                            phoneNumber = fullPhoneNumber
                        ) {
                            currentScreen = AppScreen.Otp
                        }
                    },
                    onBackToLogin = {
                        authViewModel.clearState()
                        currentScreen = AppScreen.Auth
                    },
                    errorMessage = authErrorMessage,
                    isLoading = authLoading
                )
            }

            AppScreen.Otp -> {
                OtpScreen(
                    phoneNumber = pendingPhoneNumber,
                    onVerificationSuccess = { firebaseToken ->
                        if (isRegisterFlow) {
                            authViewModel.register(
                                firebaseIdToken = firebaseToken,
                                name = pendingName,
                                email = pendingEmail
                            )
                        } else {
                            authViewModel.login(firebaseToken)
                        }
                    },
                    onBackToLogin = {
                        authViewModel.clearState()
                        currentScreen = AppScreen.Auth
                    },
                    errorMessage = authErrorMessage,
                    isLoading = authLoading
                )
            }

            AppScreen.Login -> {
                LoginScreen(
                    onLoginClick = { fullPhoneNumber ->
                        pendingPhoneNumber = fullPhoneNumber
                        isRegisterFlow = false

                        authViewModel.checkLogin(fullPhoneNumber) {
                            currentScreen = AppScreen.Otp
                        }
                    },
                    onBackClick = {
                        authViewModel.clearState()
                        currentScreen = AppScreen.Auth
                    },
                    errorMessage = authErrorMessage,
                    isLoading = authLoading
                )
            }

            AppScreen.Main -> {
                MainScreen(
                    activeOrderViewModel = activeOrderViewModel,
                    menuViewModel = menuViewModel,
                    checkoutViewModel = checkoutViewModel,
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
