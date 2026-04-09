package com.oaknroast.frontend

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storage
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
import com.oaknroast.frontend.model.UserDTOs.UserResponse
import com.oaknroast.frontend.repository.AuthRepository
import com.oaknroast.frontend.repository.CouponRepository
import com.oaknroast.frontend.repository.CustomizationRepository
import com.oaknroast.frontend.repository.MenuItemRepository
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.repository.UserRepository
import com.oaknroast.frontend.ui.AdminTab
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.screens.AccountSettingsScreen
import com.oaknroast.frontend.ui.screens.AdminNewsFeedScreen
import com.oaknroast.frontend.ui.screens.AnalyticsScreen
import com.oaknroast.frontend.ui.screens.admin.dataManagement.DataManagementScreen
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModel
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModelFactory

@Composable
fun AdminMainScreen(
    menuItemRepository: MenuItemRepository,
    customizationRepository: CustomizationRepository,
    couponRepository: CouponRepository,
    userRepository: UserRepository,
    authRepository: AuthRepository,
    orderRepository: OrderRepository,
    onLogout: () -> Unit
) {
    AppBackground {
        var selectedTab by remember { mutableStateOf(AdminTab.NEWS_POST) }

        val accountSettingsViewModel: AccountSettingsViewModel = viewModel(
            factory = AccountSettingsViewModelFactory(
                userRepository = userRepository,
                authRepository = authRepository
            )
        )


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
                            icon = Icons.Default.Article,
                            contentDescription = "News Post",
                            selected = selectedTab == AdminTab.NEWS_POST,
                            onClick = { selectedTab = AdminTab.NEWS_POST },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Analytics,
                            contentDescription = "Analytics",
                            selected = selectedTab == AdminTab.ANALYTICS,
                            onClick = { selectedTab = AdminTab.ANALYTICS },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Storage,
                            contentDescription = "Data Man.",
                            selected = selectedTab == AdminTab.DATA_MANAGEMENT,
                            onClick = { selectedTab = AdminTab.DATA_MANAGEMENT },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Person,
                            contentDescription = "Account",
                            selected = selectedTab == AdminTab.ACCOUNT,
                            onClick = { selectedTab = AdminTab.ACCOUNT },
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
                    AdminTab.NEWS_POST -> {
                        AdminNewsFeedScreen()
                    }

                    AdminTab.ANALYTICS -> {
                        AnalyticsScreen()
                    }

                    AdminTab.DATA_MANAGEMENT -> {
                        DataManagementScreen(
                            menuItemRepository = menuItemRepository,
                            customizationRepository = customizationRepository,
                            couponRepository = couponRepository,
                            userRepository = userRepository
                        )
                    }

                    AdminTab.ACCOUNT -> {
                        AccountSettingsScreen(
                            viewModel = accountSettingsViewModel,
                            onBackClick = {},
                            onLogout = onLogout,
                            onAccountDeleted = onLogout,
                            orderRepository = orderRepository,
                            authRepository = authRepository
                        )
                    }
                }
            }
        }
    }
}