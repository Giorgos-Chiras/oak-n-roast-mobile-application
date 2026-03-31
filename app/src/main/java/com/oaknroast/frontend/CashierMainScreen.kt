package com.oaknroast.frontend

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.BottomAppBar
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
import com.oaknroast.frontend.model.CashbackDTOs.LookupMethod
import com.oaknroast.frontend.model.CashbackDTOs.request.EarnCashbackRequest
import com.oaknroast.frontend.model.CashbackDTOs.request.RedeemCashbackRequest
import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackLookupResponse
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.repository.CashbackRepository
import com.oaknroast.frontend.repository.CouponRepository
import com.oaknroast.frontend.ui.CashierScanFlowScreen
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.navigation.CashierTab
import com.oaknroast.frontend.ui.screens.AccountSettingsScreen
import com.oaknroast.frontend.ui.screens.CashierOrdersScreen
import com.oaknroast.frontend.ui.screens.cashier.CashierActionScreen
import com.oaknroast.frontend.ui.screens.cashier.CashierScanScreen
import com.oaknroast.frontend.viewmodel.cashier.CashierScanViewModel
import com.oaknroast.frontend.viewmodel.cashier.CashierScanViewModelFactory
import kotlinx.coroutines.launch

@Composable
fun CashierMainScreen(
    cashbackRepository: CashbackRepository,
    couponRepository: CouponRepository,
    cashierUserId: Long?,
    onLogout: () -> Unit
){
    AppBackground {
        var selectedTab by remember { mutableStateOf(CashierTab.SCAN) }
        var scanFlowScreen by remember { mutableStateOf(CashierScanFlowScreen.SCAN) }

        var cashbackResult by remember { mutableStateOf<CashbackLookupResponse?>(null) }
        var couponResult by remember { mutableStateOf<CouponLookupResponse?>(null) }

        val cashierScanViewModel: CashierScanViewModel = viewModel(
            factory = CashierScanViewModelFactory(
                cashbackRepository = cashbackRepository,
                couponRepository = couponRepository
            )
        )

        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var isSubmitting by remember { mutableStateOf(false) }
        var lookupMethod by remember { mutableStateOf(LookupMethod.QR) }

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                BottomAppBar(
                    windowInsets = WindowInsets.navigationBars,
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
                when (selectedTab) {
                    CashierTab.SCAN -> {
                        when (scanFlowScreen) {
                            CashierScanFlowScreen.SCAN -> {
                                CashierScanScreen(
                                    viewModel = cashierScanViewModel,
                                    onCashbackFound = { response ->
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
                                        scope.launch {
                                            isSubmitting = true

                                            val result = cashbackRepository.earnCashback(
                                                EarnCashbackRequest(
                                                    customerUserId = userId,
                                                    cashierUserId = cashierUserId,
                                                    orderTotal = amount,
                                                    lookupMethod = lookupMethod
                                                )
                                            )

                                            isSubmitting = false

                                            result
                                                .onSuccess { response ->
                                                    Toast.makeText(
                                                        context,
                                                        response.message,
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    cashbackResult = cashbackResult?.copy(
                                                        availableBalance = response.newBalance
                                                    )
                                                }
                                                .onFailure { error ->
                                                    Toast.makeText(
                                                        context,
                                                        error.message ?: "Failed to earn cashback",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                        }
                                    },
                                    onRedeemClick = { userId, amount ->
                                        scope.launch {
                                            isSubmitting = true

                                            val result = cashbackRepository.redeemCashback(
                                                RedeemCashbackRequest(
                                                    customerUserId = userId,
                                                    cashierUserId = cashierUserId,
                                                    orderTotal = amount,
                                                    requestedAmount = null,
                                                    lookupMethod = lookupMethod
                                                )
                                            )

                                            isSubmitting = false

                                            result
                                                .onSuccess { response ->
                                                    Toast.makeText(
                                                        context,
                                                        response.message,
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                    cashbackResult = cashbackResult?.copy(
                                                        availableBalance = response.newBalance
                                                    )
                                                }
                                                .onFailure { error ->
                                                    Toast.makeText(
                                                        context,
                                                        error.message ?: "Failed to redeem cashback",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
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
                        CashierOrdersScreen()
                    }

                    CashierTab.ACCOUNT -> {
                        AccountSettingsScreen(onLogout = onLogout)
                    }
                }
            }
        }
    }
}