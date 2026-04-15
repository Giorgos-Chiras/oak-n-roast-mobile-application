package com.oaknroast.frontend

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.model.CashbackDTOs.LookupMethod
import com.oaknroast.frontend.model.CashbackDTOs.request.EarnCashbackRequest
import com.oaknroast.frontend.model.CashbackDTOs.request.RedeemCashbackRequest
import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackLookupResponse
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.repository.*
import com.oaknroast.frontend.ui.CashierScanFlowScreen
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.navigation.CashierTab
import com.oaknroast.frontend.ui.screens.account.AccountSettingsScreen
import com.oaknroast.frontend.ui.screens.cashier.CashierActionScreen
import com.oaknroast.frontend.ui.screens.cashier.CashierOrdersScreen
import com.oaknroast.frontend.ui.screens.cashier.CashierPreviousOrdersTabScreen
import com.oaknroast.frontend.ui.screens.cashier.CashierScanScreen
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersViewModel
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersViewModelFactory
import com.oaknroast.frontend.viewmodel.cashier.CashierScanViewModel
import com.oaknroast.frontend.viewmodel.cashier.CashierScanViewModelFactory
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModel
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModelFactory
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CashierMainScreen(
    cashbackRepository: CashbackRepository,
    couponRepository: CouponRepository,
    orderRepository: OrderRepository,
    userRepository: UserRepository,
    authRepository: AuthRepository,
    backupRepository: BackupRepository,
    activeOrderViewModel: ActiveOrderViewModel,
    storeInfoRepository: StoreInfoRepository,
    cashierUserId: Long?,
    currentUserId: Long?,
    onLogout: () -> Unit,
    savedOrderRepository: SavedOrderRepository,
    canSwitchToAdmin: Boolean = false,
    onSwitchToAdmin: () -> Unit = {},
    onHeaderBackActionChange: (((() -> Unit)?) -> Unit)? = null
) {
    AppBackground {
        var selectedTab by remember { mutableStateOf(CashierTab.SCAN) }
        var scanFlowScreen by remember { mutableStateOf(CashierScanFlowScreen.SCAN) }

        val cashierScanViewModel: CashierScanViewModel = viewModel(
            factory = CashierScanViewModelFactory(
                cashbackRepository = cashbackRepository,
                couponRepository = couponRepository
            )
        )

        val accountSettingsViewModel: AccountSettingsViewModel = viewModel(
            key = "account_settings_$currentUserId",
            factory = AccountSettingsViewModelFactory(
                userRepository = userRepository,
                authRepository = authRepository
            )
        )

        val cashierOrdersViewModel: CashierOrdersViewModel = viewModel(
            factory = CashierOrdersViewModelFactory(orderRepository)
        )

        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var isSubmitting by remember { mutableStateOf(false) }

        var cashbackResult by remember { mutableStateOf<CashbackLookupResponse?>(null) }
        var couponResult by remember { mutableStateOf<CouponLookupResponse?>(null) }
        var lookupMethod by remember { mutableStateOf(LookupMethod.QR) }

        val handleBack = {
            when {
                selectedTab == CashierTab.SCAN &&
                        scanFlowScreen != CashierScanFlowScreen.SCAN -> {
                    cashbackResult = null
                    couponResult = null
                    cashierScanViewModel.clearState()
                    scanFlowScreen = CashierScanFlowScreen.SCAN
                }

                selectedTab != CashierTab.SCAN -> {
                    selectedTab = CashierTab.SCAN
                }
            }
        }

        HandleBackPress(
            onBack = handleBack
        )

        DisposableEffect(selectedTab, scanFlowScreen, cashbackResult, couponResult) {
            val backAction: (() -> Unit)? = when {
                selectedTab == CashierTab.SCAN &&
                        scanFlowScreen != CashierScanFlowScreen.SCAN -> {
                    {
                        cashbackResult = null
                        couponResult = null
                        cashierScanViewModel.clearState()
                        scanFlowScreen = CashierScanFlowScreen.SCAN
                    }
                }

                selectedTab != CashierTab.SCAN -> {
                    { selectedTab = CashierTab.SCAN }
                }

                else -> null
            }

            onHeaderBackActionChange?.invoke(backAction)

            onDispose {
                onHeaderBackActionChange?.invoke(null)
            }
        }

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.primary,
                    tonalElevation = 0.dp,
                    modifier = Modifier.clip(
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ModernNavIcon(
                            icon = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan",
                            selected = selectedTab == CashierTab.SCAN,
                            onClick = {
                                selectedTab = CashierTab.SCAN
                            },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.ReceiptLong,
                            contentDescription = "Orders",
                            selected = selectedTab == CashierTab.ORDERS,
                            onClick = {
                                selectedTab = CashierTab.ORDERS
                            },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.History,
                            contentDescription = "Previous",
                            selected = selectedTab == CashierTab.PREVIOUS_ORDERS,
                            onClick = {
                                selectedTab = CashierTab.PREVIOUS_ORDERS
                            },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Person,
                            contentDescription = "Account",
                            selected = selectedTab == CashierTab.ACCOUNT,
                            onClick = {
                                selectedTab = CashierTab.ACCOUNT
                            },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        if (targetState.ordinal > initialState.ordinal) {
                            slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(300)
                            ) togetherWith slideOutHorizontally(
                                targetOffsetX = { -it },
                                animationSpec = tween(300)
                            )
                        } else if (targetState.ordinal < initialState.ordinal) {
                            slideInHorizontally(
                                initialOffsetX = { -it },
                                animationSpec = tween(300)
                            ) togetherWith slideOutHorizontally(
                                targetOffsetX = { it },
                                animationSpec = tween(300)
                            )
                        } else {
                            fadeIn(animationSpec = tween(300)) togetherWith
                                    fadeOut(animationSpec = tween(300))
                        }.using(SizeTransform(clip = false))
                    },
                    label = "cashierTabAnimation"
                ) { tab ->
                    when (tab) {
                        CashierTab.SCAN -> {
                            when (scanFlowScreen) {
                                CashierScanFlowScreen.SCAN -> {
                                    CashierScanScreen(
                                        viewModel = cashierScanViewModel,
                                        onCashbackFound = { response, method ->
                                            lookupMethod = method
                                            cashbackResult = response
                                            couponResult = null
                                            scanFlowScreen = CashierScanFlowScreen.DETAILS
                                        },
                                        onCouponFound = { response ->
                                            couponResult = response
                                            cashbackResult = null
                                            scanFlowScreen = CashierScanFlowScreen.DETAILS
                                        }
                                    )
                                }

                                CashierScanFlowScreen.DETAILS -> {
                                    CashierActionScreen(
                                        cashbackResult = cashbackResult,
                                        couponResult = couponResult,
                                        isSubmitting = isSubmitting,
                                        onBackClick = {
                                            cashbackResult = null
                                            couponResult = null
                                            cashierScanViewModel.clearState()
                                            scanFlowScreen = CashierScanFlowScreen.SCAN
                                        },
                                        onEarnClick = { userId, amount ->
                                            val actualCashierUserId = cashierUserId
                                            if (actualCashierUserId == null) {
                                                Result.failure(Exception("Cashier user ID is missing"))
                                            } else {
                                                isSubmitting = true

                                                val result = cashbackRepository.earnCashback(
                                                    EarnCashbackRequest(
                                                        customerUserId = userId,
                                                        cashierUserId = actualCashierUserId,
                                                        orderTotal = amount,
                                                        lookupMethod = lookupMethod.name
                                                    )
                                                )

                                                isSubmitting = false

                                                result.onSuccess { response ->
                                                    cashbackResult = cashbackResult?.copy(
                                                        availableBalance = response.newBalance
                                                    )
                                                }

                                                result.map { "Cashback earned" }
                                            }
                                        },
                                        onRedeemClick = { userId, amount ->
                                            val actualCashierUserId = cashierUserId
                                            if (actualCashierUserId == null) {
                                                Result.failure(Exception("Cashier user ID is missing"))
                                            } else {
                                                isSubmitting = true

                                                val result = cashbackRepository.redeemCashback(
                                                    RedeemCashbackRequest(
                                                        customerUserId = userId,
                                                        cashierUserId = actualCashierUserId,
                                                        orderTotal = amount,
                                                        requestedAmount = null,
                                                        lookupMethod = lookupMethod.name
                                                    )
                                                )

                                                isSubmitting = false

                                                result.onSuccess { response ->
                                                    cashbackResult = cashbackResult?.copy(
                                                        availableBalance = response.newBalance
                                                    )
                                                }

                                                result.map { "Cashback redeemed" }
                                            }
                                        },
                                        onUseCouponClick = { userCouponId ->
                                            scope.launch {
                                                isSubmitting = true

                                                val result = couponRepository.redeemUserCoupon(userCouponId)

                                                isSubmitting = false

                                                result
                                                    .onSuccess { redeemedCoupon ->
                                                        Toast.makeText(
                                                            context,
                                                            "Coupon redeemed successfully",
                                                            Toast.LENGTH_SHORT
                                                        ).show()

                                                        couponResult = couponResult?.copy(
                                                            redeemed = redeemedCoupon.redeemed,
                                                            redeemedAt = redeemedCoupon.redeemedAt
                                                        )
                                                    }
                                                    .onFailure { error ->
                                                        Toast.makeText(
                                                            context,
                                                            error.message ?: "Failed to redeem coupon",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        CashierTab.ORDERS -> {
                            CashierOrdersScreen(
                                viewModel = cashierOrdersViewModel
                            )
                        }

                        CashierTab.PREVIOUS_ORDERS -> {
                            CashierPreviousOrdersTabScreen(
                                viewModel = cashierOrdersViewModel
                            )
                        }

                        CashierTab.ACCOUNT -> {
                            AccountSettingsScreen(
                                viewModel = accountSettingsViewModel,
                                onLogout = onLogout,
                                onAccountDeleted = onLogout,
                                orderRepository = orderRepository,
                                authRepository = authRepository,
                                isAdminView = false,
                                onSwitchToAdmin = onSwitchToAdmin,
                                savedOrderRepository = savedOrderRepository,
                                activeOrderViewModel = activeOrderViewModel,
                                couponRepository = couponRepository,
                                storeInfoRepository = storeInfoRepository,
                                backupRepository = backupRepository,
                                onHeaderBackActionChange = onHeaderBackActionChange
                            )
                        }
                    }
                }
            }
        }
    }
}