package com.oaknroast.frontend.ui.screens.cashier

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.EmptyStateCard
import com.oaknroast.frontend.ui.components.cashier.CashierOrderDetailsSheet
import com.oaknroast.frontend.ui.components.cashier.CashierOrderListCard
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersUiState
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersViewModel
import kotlinx.coroutines.delay

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun CashierOrdersScreen(
    viewModel: CashierOrdersViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()
    var isRefreshing by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            viewModel.loadOrders()
        }
    )

    LaunchedEffect(uiState) {
        when (uiState) {
            is CashierOrdersUiState.Loading -> Unit
            else -> isRefreshing = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .pullRefresh(pullRefreshState)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            when (val state = uiState) {
                is CashierOrdersUiState.Loading -> {
                    if (!isRefreshing) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is CashierOrdersUiState.Error -> {
                    var showError by remember { mutableStateOf(false) }

                    LaunchedEffect(state.message) {
                        delay(5000)
                        showError = true
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (showError) {
                            BodyText(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (!isRefreshing) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is CashierOrdersUiState.Success -> {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 28.dp)
                        ) {
                            item {
                                TitleText(
                                    text = "Orders",
                                    color = OakOrange
                                )
                            }

                            item {
                                SubtitleText(
                                    text = "Today's Orders",
                                    color = TextPrimary
                                )
                            }

                            if (state.todayOrders.isEmpty()) {
                                item {
                                    EmptyStateCard("No orders for today yet.")
                                }
                            } else {
                                items(state.todayOrders) { order ->
                                    CashierOrderListCard(
                                        order = order,
                                        onClick = { viewModel.selectOrder(order) }
                                    )
                                }
                            }
                        }

                        state.selectedOrder?.let { selectedOrder ->
                            val sheetState = rememberModalBottomSheetState(
                                skipPartiallyExpanded = true
                            )

                            LaunchedEffect(state.statusUpdateError) {
                                if (state.statusUpdateError != null) {
                                    delay(3000)
                                    viewModel.clearStatusUpdateError()
                                }
                            }

                            ModalBottomSheet(
                                onDismissRequest = {
                                    viewModel.clearStatusUpdateError()
                                    viewModel.closeSelectedOrder()
                                },
                                containerColor = Background,
                                sheetState = sheetState,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    CashierOrderDetailsSheet(
                                        order = selectedOrder,
                                        customerName = null,
                                        onAcceptClick = {
                                            selectedOrder.id?.let(viewModel::acceptOrder)
                                        },
                                        onReadyClick = {
                                            selectedOrder.id?.let(viewModel::markReady)
                                        },
                                        onCompleteClick = {
                                            selectedOrder.id?.let(viewModel::markCompleted)
                                        },
                                        onCancelClick = {
                                            selectedOrder.id?.let(viewModel::cancelOrder)
                                        }
                                    )

                                    if (state.isUpdatingStatus) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Card(
                                                shape = RoundedCornerShape(20.dp),
                                                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = OakOrange,
                                                        strokeWidth = 3.dp
                                                    )
                                                    Text(
                                                        text = "Updating order...",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = TextPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            contentColor = OakOrange
        )
    }
}