package com.oaknroast.frontend

import OrderDTO
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.model.AuthDTOs.UserRole
import com.oaknroast.frontend.model.AuthDTOs.toUserRole
import com.oaknroast.frontend.remote.RetrofitClient
import com.oaknroast.frontend.remote.SessionManager
import com.oaknroast.frontend.remote.apiservices.*
import com.oaknroast.frontend.repository.*
import com.oaknroast.frontend.ui.AppScreen
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.screens.OrderDetailsScreen
import com.oaknroast.frontend.ui.screens.SplashScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.*
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackScreen
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackViewModel
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackViewModelFactory
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.ui.screens.checkout.CheckoutViewModel
import com.oaknroast.frontend.ui.screens.couponScreens.CouponsScreen
import com.oaknroast.frontend.ui.screens.menu.MenuViewModel
import com.oaknroast.frontend.ui.theme.OakNRoastTheme
import com.oaknroast.frontend.viewmodel.coupon.CouponViewModel
import com.oaknroast.frontend.viewmodel.coupon.CouponViewModelFactory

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
    val cashbackApi = remember { retrofit.create(CashbackApiService::class.java) }
    val userApi = remember { retrofit.create(UserApiService::class.java) }

    val authRepository = remember { AuthRepository(authApi) }
    val orderRepository = remember { OrderRepository(orderApi) }
    val notificationRepository = remember { NotificationRepository(notificationApi) }
    val menuRepository = remember { MenuItemRepository(menuItemApi) }
    val customizationRepository = remember { CustomizationRepository(customizationApi) }
    val cashbackRepository = remember { CashbackRepository(cashbackApi) }
    val userRepository = remember { UserRepository(userApi) }


    val authViewModel = remember {
        AuthViewModel(
            repository = authRepository,
            notificationRepository = notificationRepository,
            sessionManager = sessionManager
        )
    }

    val couponApi = remember { retrofit.create(CouponApiService::class.java) }
    val couponRepository = remember { CouponRepository(couponApi) }

    val couponViewModel: CouponViewModel = viewModel(
        factory = CouponViewModelFactory(couponRepository)
    )

    val checkoutViewModel = remember {
        CheckoutViewModel(orderRepository)
    }

    val activeOrderViewModel = remember {
        ActiveOrderViewModel(orderRepository, sessionManager)
    }

    val menuViewModel = remember {
        MenuViewModel(
            menuRepository = menuRepository,
            customizationRepository = customizationRepository
        )
    }

    val cashbackViewModel: CashbackViewModel = viewModel(
        factory = CashbackViewModelFactory(cashbackRepository)
    )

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
                activeOrderViewModel.loadActiveOrder()

                currentScreen = when (sessionManager.getUserRole().toUserRole()) {
                    UserRole.ADMIN -> AppScreen.AdminMain
                    UserRole.CASHIER -> AppScreen.CashierMain
                    UserRole.CUSTOMER -> AppScreen.CustomerMain
                }
            }
        }

        when (currentScreen) {
            AppScreen.Splash -> {
                val splashUiState = authViewModel.splashUiState

                LaunchedEffect(Unit) {
                    authViewModel.validateSavedSession(
                        onValid = {
                            activeOrderViewModel.loadActiveOrder()

                            currentScreen = when (sessionManager.getUserRole().toUserRole()) {
                                UserRole.ADMIN -> AppScreen.AdminMain
                                UserRole.CASHIER -> AppScreen.CashierMain
                                UserRole.CUSTOMER -> AppScreen.CustomerMain
                            }
                        },
                        onInvalid = {
                            currentScreen = AppScreen.Auth
                        }
                    )
                }

                SplashScreen(
                    uiState = splashUiState,
                    onRetry = {
                        authViewModel.validateSavedSession(
                            onValid = {
                                activeOrderViewModel.loadActiveOrder()

                                currentScreen = when (sessionManager.getUserRole().toUserRole()) {
                                    UserRole.ADMIN -> AppScreen.AdminMain
                                    UserRole.CASHIER -> AppScreen.CashierMain
                                    UserRole.CUSTOMER -> AppScreen.CustomerMain
                                }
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

            AppScreen.CustomerMain -> {
                val userId = sessionManager.getUserId()

                if (userId != null) {
                    CustomerMainScreen(
                        activeOrderViewModel = activeOrderViewModel,
                        menuViewModel = menuViewModel,
                        checkoutViewModel = checkoutViewModel,
                        cashbackViewModel = cashbackViewModel,
                        userId = userId,
                        onViewOrderDetails = { order ->
                            selectedOrder = order
                            currentScreen = AppScreen.OrderDetails
                        },
                        onCashbackClick = {
                            cashbackViewModel.loadCashback(userId)
                            currentScreen = AppScreen.Cashback
                        },
                        onCouponsClick = {
                            couponViewModel.loadCoupons(userId)
                            currentScreen = AppScreen.Coupons
                        },
                        onLogout = {
                            sessionManager.clearSession()
                            authViewModel.clearState()
                            currentScreen = AppScreen.Auth
                        },
                        userRepository = userRepository,
                        authRepository = authRepository,
                        orderRepository = orderRepository,
                    )
                } else {
                    currentScreen = AppScreen.Auth
                }
            }

            AppScreen.CashierMain -> {

                val cashbackApi = remember { retrofit.create(CashbackApiService::class.java) }
                val couponApi = remember { retrofit.create(CouponApiService::class.java) }

                val cashbackRepository = remember { CashbackRepository(cashbackApi) }
                val couponRepository = remember { CouponRepository(couponApi) }

                CashierMainScreen(
                    cashbackRepository = cashbackRepository,
                    couponRepository = couponRepository,
                    cashierUserId = sessionManager.getUserId(),
                    onLogout = {
                        sessionManager.clearSession()
                        authViewModel.clearState()
                        currentScreen = AppScreen.Auth
                    },
                    orderRepository = orderRepository,
                    userRepository = userRepository,
                    authRepository = authRepository,
                )
            }

            AppScreen.AdminMain -> {
                AdminMainScreen(
                    onLogout = {
                        sessionManager.clearSession()
                        authViewModel.clearState()
                        currentScreen = AppScreen.Auth
                    },
                    menuItemRepository = menuRepository,
                    customizationRepository = customizationRepository,
                    couponRepository = couponRepository,
                    userRepository = userRepository,
                    authRepository = authRepository,
                    orderRepository = orderRepository,
                )
            }

            AppScreen.OrderDetails -> {
                selectedOrder?.let { order ->
                    OrderDetailsScreen(
                        order = order,
                        onBackClick = {
                            currentScreen = AppScreen.CustomerMain
                        }
                    )
                } ?: run {
                    currentScreen = AppScreen.CustomerMain
                }
            }

            AppScreen.Cashback -> {
                val userId = sessionManager.getUserId()

                if (userId != null) {
                    CashbackScreen(
                        cashbackUiState = cashbackViewModel.uiState.collectAsState().value,
                        onBackClick = {
                            currentScreen = AppScreen.CustomerMain
                        },
                        onRetry = {
                            cashbackViewModel.refresh(userId)
                        }
                    )
                } else {
                    currentScreen = AppScreen.Auth
                }
            }

            AppScreen.Coupons -> {
                val userId = sessionManager.getUserId()
                val couponUiState by couponViewModel.uiState.collectAsState()
                val selectedCouponQr by couponViewModel.selectedCouponQr.collectAsState()

                if (userId != null) {
                    CouponsScreen(
                        couponUiState = couponUiState,
                        selectedCouponQr = selectedCouponQr,
                        onBackClick = {
                            currentScreen = AppScreen.CustomerMain
                        },
                        onRetry = {
                            couponViewModel.refresh(userId)
                        },
                        onCouponClick = { coupon ->
                            couponViewModel.loadCouponQr(coupon.id)
                        },
                        onDismissCouponDetails = {
                            couponViewModel.clearSelectedCouponQr()
                        }
                    )
                } else {
                    currentScreen = AppScreen.Auth
                }
            }
        }
    }
}