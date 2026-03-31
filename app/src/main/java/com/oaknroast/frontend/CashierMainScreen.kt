package com.oaknroast.frontend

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.repository.CashbackRepository
import com.oaknroast.frontend.repository.CouponRepository
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.navigation.CashierTab
import com.oaknroast.frontend.ui.screens.AccountSettingsScreen
import com.oaknroast.frontend.ui.screens.CashierOrdersScreen
import com.oaknroast.frontend.ui.screens.CashierScanScreen
import com.oaknroast.frontend.viewmodel.cashier.CashierScanViewModel
import com.oaknroast.frontend.viewmodel.cashier.CashierScanViewModelFactory

@Composable
fun CashierMainScreen(
    cashbackRepository: CashbackRepository,
    couponRepository: CouponRepository,
    onLogout: () -> Unit
) {
    AppBackground {
        var selectedTab by remember { mutableStateOf(CashierTab.SCAN) }

        val cashierScanViewModel: CashierScanViewModel = viewModel(
            factory = CashierScanViewModelFactory(
                cashbackRepository = cashbackRepository,
                couponRepository = couponRepository
            )
        )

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
                            onClick = { selectedTab = CashierTab.SCAN },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.ReceiptLong,
                            contentDescription = "Orders",
                            selected = selectedTab == CashierTab.ORDERS,
                            onClick = { selectedTab = CashierTab.ORDERS },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Person,
                            contentDescription = "Account",
                            selected = selectedTab == CashierTab.ACCOUNT,
                            onClick = { selectedTab = CashierTab.ACCOUNT },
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
                    CashierTab.SCAN -> CashierScanScreen(viewModel = cashierScanViewModel)
                    CashierTab.ORDERS -> CashierOrdersScreen()
                    CashierTab.ACCOUNT -> AccountSettingsScreen(onLogout = onLogout)
                }
            }
        }
    }
}