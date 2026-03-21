package com.oaknroast.frontend


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.ui.OrdersFlowScreen
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.navigation.MainTab
import com.oaknroast.frontend.ui.screens.AccountSettingsScreen
import com.oaknroast.frontend.ui.screens.HomeScreen
import com.oaknroast.frontend.ui.screens.NewsFeedScreen
import com.oaknroast.frontend.ui.screens.OrderDetailsScreen
import com.oaknroast.frontend.ui.screens.StoreInfoScreen
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel
import com.oaknroast.frontend.ui.screens.checkout.CartViewModel
import com.oaknroast.frontend.ui.screens.checkout.CheckoutScreen
import com.oaknroast.frontend.ui.screens.menu.MenuScreen

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable

fun MainScreen() {
    AppBackground {
        var selectedTab by remember { mutableStateOf(MainTab.HOME) }
        var ordersFlowScreen by remember { mutableStateOf(OrdersFlowScreen.Menu) }

        val cartViewModel: CartViewModel = viewModel()
        val activeOrderViewModel: ActiveOrderViewModel = viewModel()
        val activeOrder by activeOrderViewModel.activeOrder.collectAsState()

        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { selectedTab = MainTab.HOME },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(72.dp)
                        .offset(y = 90.dp)
                        .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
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
                            icon = Icons.Default.RssFeed,
                            contentDescription = "News Feed",
                            selected = selectedTab == MainTab.NEWS_FEED,
                            onClick = { selectedTab = MainTab.NEWS_FEED },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Store,
                            contentDescription = "Store Info",
                            selected = selectedTab == MainTab.STORE_INFO,
                            onClick = { selectedTab = MainTab.STORE_INFO },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        Spacer(modifier = Modifier.width(72.dp))

                        ModernNavIcon(
                            icon = Icons.Default.LocalCafe,
                            contentDescription = "Orders",
                            selected = selectedTab == MainTab.ORDERS,
                            onClick = { selectedTab = MainTab.ORDERS },
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        ModernNavIcon(
                            icon = Icons.Default.Person,
                            contentDescription = "Account",
                            selected = selectedTab == MainTab.ACCOUNT,
                            onClick = { selectedTab = MainTab.ACCOUNT },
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
                            HomeScreen(
                                activeOrder = activeOrder,
                                onViewOrderClick = {
                                    selectedTab = MainTab.ORDERS
                                    ordersFlowScreen = OrdersFlowScreen.OrderDetails
                                }
                            )
                        }

                        MainTab.ORDERS -> {
                            when (ordersFlowScreen) {
                                OrdersFlowScreen.Menu -> {
                                    MenuScreen(
                                        cartViewModel = cartViewModel,
                                        onCartClick = {
                                            ordersFlowScreen = OrdersFlowScreen.Checkout
                                        }
                                    )
                                }

                                OrdersFlowScreen.Checkout -> {
                                    CheckoutScreen(
                                        cartViewModel = cartViewModel,
                                        onBackClick = {
                                            ordersFlowScreen = OrdersFlowScreen.Menu
                                        },
                                        onOrderPlaced = { order ->
                                            activeOrderViewModel.setActiveOrder(order)
                                            ordersFlowScreen = OrdersFlowScreen.Menu
                                            selectedTab = MainTab.HOME
                                        }
                                    )
                                }

                                OrdersFlowScreen.OrderDetails -> {
                                    activeOrder?.let { order ->
                                        OrderDetailsScreen(
                                            order = order,
                                            onBackClick = {
                                                ordersFlowScreen = OrdersFlowScreen.Menu
                                            }
                                        )
                                    } ?: run {
                                        ordersFlowScreen = OrdersFlowScreen.Menu
                                    }
                                }
                            }
                        }

                        MainTab.ACCOUNT -> AccountSettingsScreen()
                    }
                }
            }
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
        modifier = Modifier.size(48.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (selected) Color.White else tint.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
            if (selected) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White)
                )
            }
        }
    }
}



