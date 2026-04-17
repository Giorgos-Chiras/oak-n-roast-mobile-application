package com.oaknroast.frontend

import OakHeader
import OrderDTO
import android.app.Activity
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.play.core.install.model.UpdateAvailability
import com.oaknroast.frontend.model.AppUpdateDto.AppUpdateInfoUi
import com.oaknroast.frontend.model.AppUpdateDto.UpdateRequirement
import com.oaknroast.frontend.model.AuthDTOs.UserRole
import com.oaknroast.frontend.model.AuthDTOs.toUserRole
import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto
import com.oaknroast.frontend.remote.RetrofitClient
import com.oaknroast.frontend.remote.SessionManager
import com.oaknroast.frontend.remote.apiservices.*
import com.oaknroast.frontend.repository.*
import com.oaknroast.frontend.ui.AppScreen
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.savedOrder.DeleteSavedOrderDialog
import com.oaknroast.frontend.ui.components.savedOrder.ReorderSavedOrderDialog
import com.oaknroast.frontend.ui.components.update.OptionalUpdateTopBanner
import com.oaknroast.frontend.ui.components.update.RequiredUpdateDialog
import com.oaknroast.frontend.ui.screens.OrderDetailsScreen
import com.oaknroast.frontend.ui.screens.SplashScreen
import com.oaknroast.frontend.ui.screens.account.AccountSavedOrderDetailsScreen
import com.oaknroast.frontend.ui.screens.account.AccountSavedOrdersScreen
import com.oaknroast.frontend.ui.screens.authorizationScreens.*
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackScreen
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackViewModel
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackViewModelFactory
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.ui.screens.checkout.CheckoutViewModel
import com.oaknroast.frontend.ui.screens.couponScreens.CouponsScreen
import com.oaknroast.frontend.ui.screens.menu.MenuViewModel
import com.oaknroast.frontend.ui.screens.newsFeed.NewsFeedViewModel
import com.oaknroast.frontend.ui.screens.newsFeed.NewsFeedViewModelFactory
import com.oaknroast.frontend.ui.theme.OakNRoastTheme
import com.oaknroast.frontend.utils.InAppUpdateCoordinator
import com.oaknroast.frontend.utils.getAppVersionCode
import com.oaknroast.frontend.viewmodel.coupon.CouponViewModel
import com.oaknroast.frontend.viewmodel.coupon.CouponViewModelFactory
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersViewModel
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersViewModelFactory
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoUiState
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoViewModel
import com.oaknroast.frontend.viewmodel.storeInfo.StoreInfoViewModelFactory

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
    val activity = context as? Activity

    val sessionManager = remember { SessionManager(context) }
    val retrofit = remember { RetrofitClient.create(context) }

    val authApi = remember { retrofit.create(AuthApiService::class.java) }
    val orderApi = remember { retrofit.create(OrderApiService::class.java) }
    val notificationApi = remember { retrofit.create(NotificationApiService::class.java) }
    val menuItemApi = remember { retrofit.create(MenuItemApiService::class.java) }
    val customizationApi = remember { retrofit.create(CustomizationApiService::class.java) }
    val cashbackApi = remember { retrofit.create(CashbackApiService::class.java) }
    val userApi = remember { retrofit.create(UserApiService::class.java) }
    val couponApi = remember { retrofit.create(CouponApiService::class.java) }
    val savedOrdersApi = remember { retrofit.create(SavedOrderApiService::class.java) }
    val analyticsApi = remember { retrofit.create(AdminAnalyticsApiService::class.java) }
    val storeInfoApi = remember { retrofit.create(StoreInfoApiService::class.java) }
    val newsFeedApi = remember { retrofit.create(NewsFeedApiService::class.java) }
    val backupApi = remember { retrofit.create(BackupApiService::class.java) }
    val appUpdateApi = remember { retrofit.create(AppUpdateApiService::class.java) }

    val authRepository = remember { AuthRepository(authApi) }
    val orderRepository = remember { OrderRepository(orderApi) }
    val notificationRepository = remember { NotificationRepository(notificationApi) }
    val menuRepository = remember { MenuItemRepository(menuItemApi) }
    val customizationRepository = remember { CustomizationRepository(customizationApi) }
    val cashbackRepository = remember { CashbackRepository(cashbackApi) }
    val userRepository = remember { UserRepository(userApi) }
    val couponRepository = remember { CouponRepository(couponApi) }
    val savedOrderRepository = remember { SavedOrderRepository(savedOrdersApi) }
    val analyticsRepository = remember { AdminAnalyticsRepository(analyticsApi) }
    val storeInfoRepository = remember { StoreInfoRepository(storeInfoApi) }
    val newsFeedRepository = remember { NewsFeedRepository(newsFeedApi) }
    val backupRepository = remember { BackupRepository(backupApi) }
    val appUpdateRepository = remember { AppUpdateRepository(appUpdateApi) }

    val inAppUpdateCoordinator = remember(activity) {
        activity?.let { InAppUpdateCoordinator(it) }
    }

    val updateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { }

    val authViewModel = remember {
        AuthViewModel(
            repository = authRepository,
            notificationRepository = notificationRepository,
            sessionManager = sessionManager
        )
    }

    val couponViewModel: CouponViewModel = viewModel(
        factory = CouponViewModelFactory(couponRepository)
    )

    val savedOrdersViewModel: SavedOrdersViewModel = viewModel(
        factory = SavedOrdersViewModelFactory(savedOrderRepository)
    )

    val storeInfoViewModel: StoreInfoViewModel = viewModel(
        factory = StoreInfoViewModelFactory(storeInfoRepository)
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

    val newsFeedViewModel: NewsFeedViewModel = viewModel(
        factory = NewsFeedViewModelFactory(newsFeedRepository, context)
    )

    val authState = authViewModel.uiState
    val authErrorMessage = when (val state = authState) {
        is AuthUiState.Error -> state.message
        else -> null
    }
    val authLoading = authState is AuthUiState.Loading

    val savedOrdersUiState by savedOrdersViewModel.uiState.collectAsState()
    val storeUiState by storeInfoViewModel.uiState.collectAsState()
    val activeOrder by activeOrderViewModel.activeOrder.collectAsState()

    val isStoreClosed = when (storeUiState) {
        is StoreInfoUiState.Success ->
            (storeUiState as StoreInfoUiState.Success).storeInfo.isClosed == true
        else -> true
    }

    var pendingName by remember { mutableStateOf("") }
    var pendingEmail by remember { mutableStateOf("") }
    var pendingPhoneNumber by remember { mutableStateOf("") }
    var isRegisterFlow by remember { mutableStateOf(false) }

    var currentScreen by remember { mutableStateOf(AppScreen.Splash) }
    var selectedOrder by remember { mutableStateOf<OrderDTO?>(null) }

    var selectedSavedOrder by remember { mutableStateOf<SavedOrderDto?>(null) }
    var selectedSavedOrderDetails by remember { mutableStateOf<OrderDTO?>(null) }

    var showDeleteSavedOrderDialog by remember { mutableStateOf(false) }
    var showSavedOrderDeletedSuccessDialog by remember { mutableStateOf(false) }

    var showReorderSavedOrderDialog by remember { mutableStateOf(false) }
    var selectedReorderSavedOrder by remember { mutableStateOf<SavedOrderDto?>(null) }
    var selectedReorderOrder by remember { mutableStateOf<OrderDTO?>(null) }
    var pendingReorderedOrder by remember { mutableStateOf<OrderDTO?>(null) }

    var customerHeaderBackAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var cashierHeaderBackAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var adminHeaderBackAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    var updateUi by remember { mutableStateOf<AppUpdateInfoUi?>(null) }
    var playUpdateInfo by remember {
        mutableStateOf<com.google.android.play.core.appupdate.AppUpdateInfo?>(null)
    }
    var optionalUpdateDismissed by remember { mutableStateOf(false) }
    var hasCheckedForUpdate by remember { mutableStateOf(false) }
    var isCheckingForUpdate by remember { mutableStateOf(true) }

    val isRequiredUpdate = updateUi?.requirement == UpdateRequirement.REQUIRED

    val showOptionalUpdateBanner =
        updateUi?.requirement == UpdateRequirement.OPTIONAL &&
                !optionalUpdateDismissed &&
                currentScreen !in listOf(
            AppScreen.Splash,
            AppScreen.Auth,
            AppScreen.Login,
            AppScreen.Register,
            AppScreen.Otp
        )

    fun clearTransientAuthState() {
        pendingName = ""
        pendingEmail = ""
        pendingPhoneNumber = ""
        isRegisterFlow = false
    }

    fun clearSavedOrderNavigationState() {
        selectedSavedOrder = null
        selectedSavedOrderDetails = null
        selectedReorderSavedOrder = null
        selectedReorderOrder = null
        pendingReorderedOrder = null
        showDeleteSavedOrderDialog = false
        showSavedOrderDeletedSuccessDialog = false
        showReorderSavedOrderDialog = false
    }

    fun navigateToHomeForCurrentUser() {
        currentScreen = when (authViewModel.currentUser?.role?.toUserRole()) {
            UserRole.ADMIN -> AppScreen.AdminMain
            UserRole.CASHIER -> AppScreen.CashierMain
            UserRole.CUSTOMER -> AppScreen.CustomerMain
            null -> AppScreen.Auth
        }
    }

    fun performLogout() {
        authViewModel.logout()
        clearTransientAuthState()
        clearSavedOrderNavigationState()
        selectedOrder = null
        currentScreen = AppScreen.Auth
    }

    fun startBackendDrivenUpdate() {
        val coordinator = inAppUpdateCoordinator ?: return
        val info = playUpdateInfo ?: return
        val ui = updateUi ?: return

        coordinator.launchUpdate(
            updateInfo = info,
            requirement = ui.requirement,
            launcher = updateLauncher
        )
    }

    LaunchedEffect(activeOrder) {
        savedOrdersViewModel.setHasActiveOrder(activeOrder != null)
    }

    LaunchedEffect(Unit) {
        if (hasCheckedForUpdate) return@LaunchedEffect
        hasCheckedForUpdate = true

        val coordinator = inAppUpdateCoordinator
        if (coordinator == null) {
            isCheckingForUpdate = false
            return@LaunchedEffect
        }

        try {
            val versionCode = getAppVersionCode(context)
            val backendUpdate = appUpdateRepository.getUpdatePolicy(versionCode)

            if (backendUpdate != null) {
                coordinator.getPlayUpdateInfo { info ->
                    playUpdateInfo = info
                    updateUi = if (info != null) backendUpdate else null
                    isCheckingForUpdate = false
                }
            } else {
                isCheckingForUpdate = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            isCheckingForUpdate = false
        }
    }

    LaunchedEffect(updateUi) {
        val ui = updateUi ?: return@LaunchedEffect
        if (ui.requirement != UpdateRequirement.REQUIRED) return@LaunchedEffect

        inAppUpdateCoordinator?.getPlayUpdateInfo { info ->
            if (
                info != null &&
                info.updateAvailability() ==
                UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            ) {
                playUpdateInfo = info
                startBackendDrivenUpdate()
            }
        }
    }

    AppBackground {
        Box(modifier = Modifier.fillMaxSize()) {

            when (currentScreen) {
                AppScreen.Splash -> {
                    val splashUiState = authViewModel.splashUiState

                    LaunchedEffect(isCheckingForUpdate, isRequiredUpdate) {
                        if (isCheckingForUpdate) return@LaunchedEffect
                        if (isRequiredUpdate) return@LaunchedEffect

                        authViewModel.validateSavedSession(
                            onValid = {
                                activeOrderViewModel.loadActiveOrder()
                                navigateToHomeForCurrentUser()
                            },
                            onInvalid = {
                                clearTransientAuthState()
                                currentScreen = AppScreen.Auth
                            }
                        )
                    }

                    SplashScreen(
                        uiState = splashUiState,
                        onRetry = {
                            if (isCheckingForUpdate || isRequiredUpdate) return@SplashScreen

                            authViewModel.validateSavedSession(
                                onValid = {
                                    activeOrderViewModel.loadActiveOrder()
                                    navigateToHomeForCurrentUser()
                                },
                                onInvalid = {
                                    clearTransientAuthState()
                                    currentScreen = AppScreen.Auth
                                }
                            )
                        },
                        suppressErrorDialog = isRequiredUpdate
                    )

                    if (isRequiredUpdate) {
                        RequiredUpdateDialog(
                            title = updateUi?.title ?: "Update required",
                            message = updateUi?.message
                                ?: "Please update the app to continue.",
                            onUpdateNow = {
                                startBackendDrivenUpdate()
                            }
                        )
                    }
                }

                AppScreen.Auth -> {
                    AuthEntryScreen(
                        onLoginClick = {
                            authViewModel.clearState()
                            clearTransientAuthState()
                            currentScreen = AppScreen.Login
                        },
                        onRegisterClick = {
                            authViewModel.clearState()
                            clearTransientAuthState()
                            currentScreen = AppScreen.Register
                        }
                    )
                }

                else -> {
                    Scaffold(
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            val globalBackAction: (() -> Unit)? = when (currentScreen) {
                                AppScreen.Register,
                                AppScreen.Login,
                                AppScreen.Otp -> ({
                                    authViewModel.clearState()
                                    clearTransientAuthState()
                                    currentScreen = AppScreen.Auth
                                })

                                AppScreen.OrderDetails,
                                AppScreen.Cashback,
                                AppScreen.Coupons -> ({
                                    currentScreen = AppScreen.CustomerMain
                                })

                                AppScreen.SavedOrders -> ({
                                    clearSavedOrderNavigationState()
                                    currentScreen = AppScreen.CustomerMain
                                })

                                AppScreen.SavedOrderDetails -> ({
                                    currentScreen = AppScreen.SavedOrders
                                })

                                else -> null
                            }

                            val resolvedBackAction = when (currentScreen) {
                                AppScreen.CustomerMain -> customerHeaderBackAction
                                AppScreen.CashierMain -> cashierHeaderBackAction
                                AppScreen.AdminMain -> adminHeaderBackAction
                                else -> globalBackAction
                            }

                            OakHeader(
                                onBackClick = resolvedBackAction
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .consumeWindowInsets(innerPadding)
                        ) {
                            when (currentScreen) {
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
                                            clearTransientAuthState()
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
                                            pendingName = ""
                                            pendingEmail = ""
                                            isRegisterFlow = false

                                            authViewModel.checkLogin(fullPhoneNumber) {
                                                currentScreen = AppScreen.Otp
                                            }
                                        },
                                        onBackClick = {
                                            authViewModel.clearState()
                                            clearTransientAuthState()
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
                                                    email = pendingEmail,
                                                    onSuccess = {
                                                        activeOrderViewModel.loadActiveOrder()
                                                        clearTransientAuthState()
                                                        navigateToHomeForCurrentUser()
                                                    }
                                                )
                                            } else {
                                                authViewModel.login(
                                                    firebaseIdToken = firebaseToken,
                                                    onSuccess = {
                                                        activeOrderViewModel.loadActiveOrder()
                                                        clearTransientAuthState()
                                                        navigateToHomeForCurrentUser()
                                                    }
                                                )
                                            }
                                        },
                                        onBackToLogin = {
                                            authViewModel.clearState()
                                            clearTransientAuthState()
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
                                            onSavedOrdersClick = {
                                                savedOrdersViewModel.loadSavedOrders()
                                                activeOrderViewModel.loadActiveOrder()
                                                currentScreen = AppScreen.SavedOrders
                                            },
                                            onLogout = {
                                                performLogout()
                                            },
                                            userRepository = userRepository,
                                            authRepository = authRepository,
                                            orderRepository = orderRepository,
                                            savedOrderRepository = savedOrderRepository,
                                            couponRepository = couponRepository,
                                            storeInfoRepository = storeInfoRepository,
                                            newsFeedRepository = newsFeedRepository,
                                            newsFeedViewModel = newsFeedViewModel,
                                            backupRepository = backupRepository,
                                            onHeaderBackActionChange = { action ->
                                                customerHeaderBackAction = action
                                            }
                                        )
                                    } else {
                                        performLogout()
                                    }
                                }

                                AppScreen.CashierMain -> {
                                    val isAdminUser =
                                        authViewModel.currentUser?.role?.toUserRole() == UserRole.ADMIN

                                    CashierMainScreen(
                                        cashbackRepository = cashbackRepository,
                                        couponRepository = couponRepository,
                                        cashierUserId = sessionManager.getUserId(),
                                        currentUserId = authViewModel.currentUser?.id,
                                        onLogout = {
                                            performLogout()
                                        },
                                        orderRepository = orderRepository,
                                        userRepository = userRepository,
                                        authRepository = authRepository,
                                        canSwitchToAdmin = isAdminUser,
                                        onSwitchToAdmin = {
                                            if (isAdminUser) {
                                                currentScreen = AppScreen.AdminMain
                                            }
                                        },
                                        savedOrderRepository = savedOrderRepository,
                                        activeOrderViewModel = activeOrderViewModel,
                                        storeInfoRepository = storeInfoRepository,
                                        backupRepository = backupRepository,
                                        onHeaderBackActionChange = { action ->
                                            cashierHeaderBackAction = action
                                        }
                                    )
                                }

                                AppScreen.AdminMain -> {
                                    AdminMainScreen(
                                        onLogout = {
                                            performLogout()
                                        },
                                        menuItemRepository = menuRepository,
                                        customizationRepository = customizationRepository,
                                        couponRepository = couponRepository,
                                        userRepository = userRepository,
                                        authRepository = authRepository,
                                        orderRepository = orderRepository,
                                        currentUserId = authViewModel.currentUser?.id,
                                        onSwitchToCashier = {
                                            currentScreen = AppScreen.CashierMain
                                        },
                                        savedOrderRepository = savedOrderRepository,
                                        activeOrderViewModel = activeOrderViewModel,
                                        newsFeedViewModel = newsFeedViewModel,
                                        analyticsRepository = analyticsRepository,
                                        storeInfoRepository = storeInfoRepository,
                                        backupRepository = backupRepository,
                                        onHeaderBackActionChange = { action ->
                                            adminHeaderBackAction = action
                                        }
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
                                        val cashbackUiState by cashbackViewModel.uiState.collectAsState()

                                        CashbackScreen(
                                            cashbackUiState = cashbackUiState,
                                            onBackClick = {
                                                currentScreen = AppScreen.CustomerMain
                                            },
                                            onRetry = {
                                                cashbackViewModel.refresh(userId)
                                            }
                                        )
                                    } else {
                                        performLogout()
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
                                        performLogout()
                                    }
                                }

                                AppScreen.SavedOrders -> {
                                    AccountSavedOrdersScreen(
                                        savedOrders = savedOrdersUiState.savedOrders,
                                        orderRepository = orderRepository,
                                        isLoading = savedOrdersUiState.isLoading,
                                        errorMessage = savedOrdersUiState.errorMessage,
                                        isDeleting = savedOrdersUiState.isDeleting,
                                        isReordering = savedOrdersUiState.isReordering,
                                        hasActiveOrder = savedOrdersUiState.hasActiveOrder,
                                        isStoreClosed = isStoreClosed,
                                        showReorderSuccessDialog = savedOrdersUiState.showReorderSuccessDialog,
                                        reorderSuccessMessage = savedOrdersUiState.reorderSuccessMessage,
                                        onDismissReorderSuccessDialog = {
                                            savedOrdersViewModel.dismissReorderSuccessDialog()

                                            pendingReorderedOrder?.let { reorderedOrder ->
                                                selectedOrder = reorderedOrder
                                                pendingReorderedOrder = null
                                                currentScreen = AppScreen.OrderDetails
                                            }
                                        },
                                        onBackClick = {
                                            clearSavedOrderNavigationState()
                                            currentScreen = AppScreen.CustomerMain
                                        },
                                        onViewClick = { savedOrder, order ->
                                            selectedSavedOrder = savedOrder
                                            selectedSavedOrderDetails = order
                                            currentScreen = AppScreen.SavedOrderDetails
                                        },
                                        onReorderClick = { savedOrder, order ->
                                            selectedReorderSavedOrder = savedOrder
                                            selectedReorderOrder = order
                                            showReorderSavedOrderDialog = true
                                        },
                                        onDeleteClick = { savedOrder ->
                                            selectedSavedOrder = savedOrder
                                            showDeleteSavedOrderDialog = true
                                        }
                                    )
                                }

                                AppScreen.SavedOrderDetails -> {
                                    val savedOrder = selectedSavedOrder
                                    val order = selectedSavedOrderDetails

                                    if (savedOrder != null && order != null) {
                                        AccountSavedOrderDetailsScreen(
                                            savedOrder = savedOrder,
                                            order = order,
                                            onBackClick = {
                                                currentScreen = AppScreen.SavedOrders
                                            },
                                            onReorderClick = {
                                                selectedReorderSavedOrder = savedOrder
                                                selectedReorderOrder = order
                                                showReorderSavedOrderDialog = true
                                            },
                                            onDeleteClick = {
                                                showDeleteSavedOrderDialog = true
                                            },
                                            isDeleting = savedOrdersUiState.isDeleting,
                                            isReordering = savedOrdersUiState.isReordering
                                        )
                                    } else {
                                        currentScreen = AppScreen.SavedOrders
                                    }
                                }

                                AppScreen.Splash,
                                AppScreen.Auth -> Unit
                            }
                        }
                    }
                }
            }

            if (showOptionalUpdateBanner) {
                OptionalUpdateTopBanner(
                    visible = true,
                    title = updateUi?.title ?: "Update available",
                    message = updateUi?.message ?: "A new version is available.",
                    onUpdateClick = {
                        startBackendDrivenUpdate()
                    },
                    onDismissClick = {
                        optionalUpdateDismissed = true
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }

    if (showReorderSavedOrderDialog && selectedReorderSavedOrder != null && selectedReorderOrder != null) {
        ReorderSavedOrderDialog(
            savedOrderName = selectedReorderSavedOrder!!.name,
            order = selectedReorderOrder!!,
            isSubmitting = savedOrdersUiState.isReordering,
            onDismiss = {
                showReorderSavedOrderDialog = false
                savedOrdersViewModel.clearMessages()
            },
            onConfirm = { pickupTime ->
                savedOrdersViewModel.reorderSavedOrder(
                    savedOrderId = selectedReorderSavedOrder!!.id,
                    pickupTime = pickupTime
                ) { reorderedOrder ->
                    activeOrderViewModel.setActiveOrder(reorderedOrder)
                    showReorderSavedOrderDialog = false
                    pendingReorderedOrder = reorderedOrder
                }
            }
        )
    }

    if (showDeleteSavedOrderDialog && selectedSavedOrder != null) {
        DeleteSavedOrderDialog(
            isDeleting = savedOrdersUiState.isDeleting,
            onDismiss = {
                showDeleteSavedOrderDialog = false
                savedOrdersViewModel.clearMessages()
            },
            onConfirmDelete = {
                savedOrdersViewModel.deleteSavedOrder(selectedSavedOrder!!.id)
            }
        )
    }

    if (showSavedOrderDeletedSuccessDialog) {
        SuccessDialog(
            title = "Saved Order Deleted",
            message = "The saved order was deleted successfully.",
            onDismiss = {
                showSavedOrderDeletedSuccessDialog = false
                savedOrdersViewModel.clearMessages()
            }
        )
    }

    LaunchedEffect(savedOrdersUiState.successMessage) {
        if (savedOrdersUiState.successMessage == "Saved order deleted.") {
            showDeleteSavedOrderDialog = false
            showSavedOrderDeletedSuccessDialog = true

            if (currentScreen == AppScreen.SavedOrderDetails) {
                currentScreen = AppScreen.SavedOrders
            }

            savedOrdersViewModel.loadSavedOrders()
        }
    }
}