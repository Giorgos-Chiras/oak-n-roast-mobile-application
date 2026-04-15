package com.oaknroast.frontend

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.repository.*
import com.oaknroast.frontend.ui.AdminTab
import com.oaknroast.frontend.ui.components.AccountSettings.AccountSettingsSection
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.screens.account.AccountSettingsScreen
import com.oaknroast.frontend.ui.screens.admin.analytics.AnalyticsScreen
import com.oaknroast.frontend.ui.screens.admin.dataManagement.DataManagementScreen
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.ui.screens.newsFeed.NewsFeedScreenAdmin
import com.oaknroast.frontend.ui.screens.newsFeed.NewsFeedViewModel
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsViewModel
import com.oaknroast.frontend.viewmodel.Analytics.AnalyticsViewModelFactory
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModel
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AdminMainScreen(
    menuItemRepository: MenuItemRepository,
    customizationRepository: CustomizationRepository,
    couponRepository: CouponRepository,
    userRepository: UserRepository,
    authRepository: AuthRepository,
    orderRepository: OrderRepository,
    savedOrderRepository: SavedOrderRepository,
    analyticsRepository: AdminAnalyticsRepository,
    storeInfoRepository: StoreInfoRepository,
    backupRepository: BackupRepository,
    activeOrderViewModel: ActiveOrderViewModel,
    newsFeedViewModel: NewsFeedViewModel,
    currentUserId: Long?,
    onLogout: () -> Unit,
    onSwitchToCashier: () -> Unit,
) {
    AppBackground {
        var selectedTab by remember { mutableStateOf(AdminTab.DATA_MANAGEMENT) }
        var accountSection by remember { mutableStateOf(AccountSettingsSection.MENU) }

        val accountSettingsViewModel: AccountSettingsViewModel = viewModel(
            key = "account_settings_$currentUserId",
            factory = AccountSettingsViewModelFactory(
                userRepository = userRepository,
                authRepository = authRepository
            )
        )

        val analyticsViewModel: AnalyticsViewModel = viewModel(
            key = "analytics_$currentUserId",
            factory = AnalyticsViewModelFactory(
                analyticsRepository = analyticsRepository,
                userRepository = userRepository
            )
        )

        val analyticsUiState by analyticsViewModel.uiState.collectAsStateWithLifecycle()

        val handleBack = {
            when {
                selectedTab == AdminTab.ACCOUNT &&
                        accountSection != AccountSettingsSection.MENU -> {
                    accountSection = AccountSettingsSection.MENU
                }

                selectedTab != AdminTab.DATA_MANAGEMENT -> {
                    selectedTab = AdminTab.DATA_MANAGEMENT
                }
            }
        }

        HandleBackPress(
            onBack = handleBack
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
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        ModernNavIcon(
                            icon = Icons.Default.Storage,
                            contentDescription = "Data",
                            selected = selectedTab == AdminTab.DATA_MANAGEMENT,
                            onClick = { selectedTab = AdminTab.DATA_MANAGEMENT },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.DynamicFeed,
                            contentDescription = "News",
                            selected = selectedTab == AdminTab.NEWS_POST,
                            onClick = { selectedTab = AdminTab.NEWS_POST },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Analytics,
                            contentDescription = "Analytics",
                            selected = selectedTab == AdminTab.ANALYTICS,
                            onClick = {
                                selectedTab = AdminTab.ANALYTICS
                                if (analyticsUiState.allAnalytics == null &&
                                    analyticsUiState.userAnalytics == null &&
                                    !analyticsUiState.isLoading
                                ) {
                                    analyticsViewModel.loadAllAnalytics()
                                }
                            },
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val initialIndex = when (initialState) {
                            AdminTab.DATA_MANAGEMENT -> 0
                            AdminTab.NEWS_POST -> 1
                            AdminTab.ANALYTICS -> 2
                            AdminTab.ACCOUNT -> 3
                        }

                        val targetIndex = when (targetState) {
                            AdminTab.DATA_MANAGEMENT -> 0
                            AdminTab.NEWS_POST -> 1
                            AdminTab.ANALYTICS -> 2
                            AdminTab.ACCOUNT -> 3
                        }

                        if (targetIndex > initialIndex) {
                            slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(300)
                            ) togetherWith slideOutHorizontally(
                                targetOffsetX = { -it },
                                animationSpec = tween(300)
                            )
                        } else if (targetIndex < initialIndex) {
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
                    label = "tabAnimation"
                ) { tab ->
                    when (tab) {

                        AdminTab.DATA_MANAGEMENT -> {
                            DataManagementScreen(
                                menuItemRepository = menuItemRepository,
                                customizationRepository = customizationRepository,
                                couponRepository = couponRepository,
                                userRepository = userRepository,
                                storeInfoRepository = storeInfoRepository
                            )
                        }
                        AdminTab.NEWS_POST -> {
                            val uiState by newsFeedViewModel.uiState.collectAsState()
                            NewsFeedScreenAdmin(
                                uiState = uiState,
                                onRefresh = { newsFeedViewModel.refresh() },
                                viewModel = newsFeedViewModel
                            )

                        }

                        AdminTab.ANALYTICS -> {
                            AnalyticsScreen(
                                uiState = analyticsUiState,
                                onPhoneNumberChange = analyticsViewModel::onPhoneNumberChange,
                                onCountryChange = analyticsViewModel::onCountryChange,
                                onLoadAllAnalytics = analyticsViewModel::loadAllAnalytics,
                                onLoadUserAnalytics = analyticsViewModel::loadUserAnalytics,
                                onHideWidget = analyticsViewModel::hideWidget,
                                onUnhideWidget = analyticsViewModel::unhideWidget,
                                onDismissError = analyticsViewModel::dismissError,
                                onDismissReportMessage = analyticsViewModel::dismissReportMessage,
                                onCreateReport = analyticsViewModel::createReport
                            )
                        }



                        AdminTab.ACCOUNT -> {
                            AccountSettingsScreen(
                                viewModel = accountSettingsViewModel,
                                onLogout = onLogout,
                                onAccountDeleted = onLogout,
                                orderRepository = orderRepository,
                                authRepository = authRepository,
                                couponRepository = couponRepository,
                                isAdminView = true,
                                onSwitchToCashier = onSwitchToCashier,
                                savedOrderRepository = savedOrderRepository,
                                activeOrderViewModel = activeOrderViewModel,
                                storeInfoRepository = storeInfoRepository,
                                backupRepository = backupRepository
                            )
                        }
                    }
                }
            }
        }
    }
}