package com.oaknroast.frontend


import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.repository.AuthRepository
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.repository.SavedOrderRepository
import com.oaknroast.frontend.repository.UserRepository
import com.oaknroast.frontend.ui.OrdersFlowScreen
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.navigation.MainTab
import com.oaknroast.frontend.ui.screens.AccountSettingsScreen
import com.oaknroast.frontend.ui.screens.HomeScreen
import com.oaknroast.frontend.ui.screens.NewsFeedScreen
import com.oaknroast.frontend.ui.screens.StoreInfoScreen
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackViewModel
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.ui.screens.checkout.CartViewModel
import com.oaknroast.frontend.ui.screens.checkout.CheckoutScreen
import com.oaknroast.frontend.ui.screens.checkout.CheckoutViewModel
import com.oaknroast.frontend.ui.screens.menu.MenuScreen
import com.oaknroast.frontend.ui.screens.menu.MenuViewModel
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersViewModel
import com.oaknroast.frontend.viewmodel.savedOrder.SavedOrdersViewModelFactory
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModel
import com.oaknroast.frontend.viewmodel.user.AccountSettingsViewModelFactory

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun CustomerMainScreen(
    activeOrderViewModel: ActiveOrderViewModel,
    menuViewModel: MenuViewModel,
    checkoutViewModel: CheckoutViewModel,
    cashbackViewModel: CashbackViewModel,
    userRepository: UserRepository,
    orderRepository: OrderRepository,
    authRepository: AuthRepository,
    savedOrderRepository: SavedOrderRepository,
    userId: Long,
    onViewOrderDetails: (OrderDTO) -> Unit,
    onCashbackClick: () -> Unit,
    onCouponsClick: () -> Unit,
    onLogout: () -> Unit
) {
    AppBackground {
        var selectedTab by remember { mutableStateOf(MainTab.HOME) }
        var ordersFlowScreen by remember { mutableStateOf(OrdersFlowScreen.Menu) }

        val cartViewModel: CartViewModel = viewModel()
        val activeOrder by activeOrderViewModel.activeOrder.collectAsState()
        val isCancelling by activeOrderViewModel.isCancelling.collectAsState()
        val cashbackUiState by cashbackViewModel.uiState.collectAsState()
        var showCancelDialog by remember { mutableStateOf(false) }

        val accountSettingsViewModel: AccountSettingsViewModel = viewModel(
            key = "account_settings_$userId",
            factory = AccountSettingsViewModelFactory(
                userRepository = userRepository,
                authRepository = authRepository
            )
        )

        val savedOrdersViewModel: SavedOrdersViewModel = viewModel(
            factory = SavedOrdersViewModelFactory(
                repository = savedOrderRepository
            )
        )

        val savedOrdersUiState by savedOrdersViewModel.uiState.collectAsState()


        val handleBack = {
            when {
                showCancelDialog -> {
                    if (!isCancelling) {
                        showCancelDialog = false
                    }
                }

                selectedTab == MainTab.ORDERS &&
                        ordersFlowScreen == OrdersFlowScreen.Checkout -> {
                    ordersFlowScreen = OrdersFlowScreen.Menu
                }

                selectedTab != MainTab.HOME -> {
                    ordersFlowScreen = OrdersFlowScreen.Menu
                    selectedTab = MainTab.HOME
                }
            }
        }

        HandleBackPress(
            onBack = handleBack
        )

        LaunchedEffect(userId) {
            cashbackViewModel.loadCashback(userId)
        }

        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        ordersFlowScreen = OrdersFlowScreen.Menu
                        selectedTab = MainTab.HOME
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(72.dp)
                        .offset(y = 90.dp)
                        .shadow(elevation = 8.dp, shape = CircleShape, clip = false),
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        modifier = Modifier.size(32.dp)
                    )
                }
            },
            floatingActionButtonPosition = FabPosition.Center,
            bottomBar = {
                BottomAppBar(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        ),
                    containerColor = MaterialTheme.colorScheme.primary,
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ModernNavIcon(
                            icon = Icons.Default.DynamicFeed,
                            contentDescription = "News",
                            selected = selectedTab == MainTab.NEWS_FEED,
                            onClick = {
                                ordersFlowScreen = OrdersFlowScreen.Menu
                                selectedTab = MainTab.NEWS_FEED
                            },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Store,
                            contentDescription = "About",
                            selected = selectedTab == MainTab.STORE_INFO,
                            onClick = {
                                ordersFlowScreen = OrdersFlowScreen.Menu
                                selectedTab = MainTab.STORE_INFO
                            },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        Spacer(modifier = Modifier.width(72.dp))

                        ModernNavIcon(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "Order",
                            selected = selectedTab == MainTab.ORDERS,
                            onClick = {
                                selectedTab = MainTab.ORDERS
                            },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Person,
                            contentDescription = "Account",
                            selected = selectedTab == MainTab.ACCOUNT,
                            onClick = {
                                ordersFlowScreen = OrdersFlowScreen.Menu
                                selectedTab = MainTab.ACCOUNT
                            },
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
                        if (targetState.ordinal > initialState.ordinal) {
                            slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(300)
                            ) with slideOutHorizontally(
                                targetOffsetX = { -it },
                                animationSpec = tween(300)
                            )
                        } else if (targetState.ordinal < initialState.ordinal) {
                            slideInHorizontally(
                                initialOffsetX = { -it },
                                animationSpec = tween(300)
                            ) with slideOutHorizontally(
                                targetOffsetX = { it },
                                animationSpec = tween(300)
                            )
                        } else {
                            fadeIn(animationSpec = tween(300)) with
                                    fadeOut(animationSpec = tween(300))
                        }.using(SizeTransform(clip = false))
                    },
                    label = "tabAnimation"
                ) { tab ->
                    when (tab) {
                        MainTab.NEWS_FEED -> NewsFeedScreen()

                        MainTab.STORE_INFO -> StoreInfoScreen()

                        MainTab.HOME -> {
                            val savedOrdersUiState by savedOrdersViewModel.uiState.collectAsState()

                            HomeScreen(
                                activeOrder = activeOrder,
                                cashbackUiState = cashbackUiState,
                                savedOrdersUiState = savedOrdersUiState,
                                onCashbackClick = onCashbackClick,
                                onCouponsClick = onCouponsClick,
                                onRetryCashback = {
                                    cashbackViewModel.refresh(userId)
                                },
                                onViewOrderClick = {
                                    activeOrder?.let { order ->
                                        onViewOrderDetails(order)
                                    }
                                },
                                onCancelOrderClick = {
                                    showCancelDialog = true
                                },
                                onSaveOrderConfirm = { name ->
                                    activeOrder?.let { order ->
                                        savedOrdersViewModel.saveOrder(
                                            orderId = order.id!!,
                                            name = name,
                                            userId = userId
                                        )
                                    }
                                },
                                onDismissSaveMessages = {
                                    savedOrdersViewModel.clearMessages()
                                },
                                isCancelling = isCancelling
                            )
                        }

                        MainTab.ORDERS -> {
                            when (ordersFlowScreen) {
                                OrdersFlowScreen.Menu -> {
                                    MenuScreen(
                                        viewModel = menuViewModel,
                                        cartViewModel = cartViewModel,
                                        onCartClick = {
                                            ordersFlowScreen = OrdersFlowScreen.Checkout
                                        }
                                    )
                                }

                                OrdersFlowScreen.Checkout -> {
                                    CheckoutScreen(
                                        checkoutViewModel = checkoutViewModel,
                                        cartViewModel = cartViewModel,
                                        hasActiveOrder = activeOrderViewModel.activeOrder.collectAsState().value
                                            ?.orderStatus?.uppercase() !in setOf("COMPLETED", "CANCELLED", null),
                                        onBackClick = {
                                            ordersFlowScreen = OrdersFlowScreen.Menu
                                        },
                                        onOrderPlaced = { order ->
                                            activeOrderViewModel.setActiveOrder(order)
                                            ordersFlowScreen = OrdersFlowScreen.Menu
                                            selectedTab = MainTab.HOME
                                            cashbackViewModel.refresh(userId)
                                        }
                                    )
                                }
                            }
                        }

                        MainTab.ACCOUNT -> {
                            AccountSettingsScreen(
                                viewModel = accountSettingsViewModel,
                                onLogout = onLogout,
                                onAccountDeleted = onLogout,
                                orderRepository = orderRepository,
                                authRepository = authRepository,
                                savedOrderRepository = savedOrderRepository
                            )
                        }
                    }
                }
            }
        }

        if (showCancelDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!isCancelling) showCancelDialog = false
                },
                title = {
                    TitleText(text = "Cancel Order?")
                },
                text = {
                    Column {
                        SubtitleText(
                            text = "Are you sure you want to cancel your current order?",
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        BodyText(
                            text = "This action cannot be undone.",
                            color = Color(0xFF880808)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            activeOrderViewModel.cancelActiveOrder()
                            showCancelDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF880808),
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        enabled = !isCancelling
                    ) {
                        if (isCancelling) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            SubtitleText(
                                text = "Yes, Cancel",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showCancelDialog = false
                        },
                        enabled = !isCancelling
                    ) {
                        SubtitleText(
                            text = "Keep Order",
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun ModernNavIcon(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    tint: Color
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(64.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (selected) Color.White else tint.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = contentDescription,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else tint.copy(alpha = 0.7f),
                maxLines = 1
            )

            if (selected) {
                Spacer(modifier = Modifier.height(3.dp))

                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White)
                )
            }
        }
    }
}

