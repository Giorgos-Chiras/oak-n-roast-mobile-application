package com.oaknroast.frontend.ui.screens.cashier

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.EmptyStateCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.cashier.CashierOrderDetailsSheet
import com.oaknroast.frontend.ui.components.cashier.CashierOrderListCard
import com.oaknroast.frontend.ui.components.cashier.PreviousOrdersDatePickerField
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersUiState
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersViewModel

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierOrdersScreen(
    viewModel: CashierOrdersViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is CashierOrdersUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is CashierOrdersUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                BodyText(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        is CashierOrdersUiState.Success -> {
            val visiblePreviousOrders =
                state.previousOrders.take(state.previousOrdersVisibleCount)

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        TitleText(
                            text = "Orders",
                            color = OakOrange
                        )
                    }

                    item {
                        SubtitleText(
                            text = "Today's active orders first. Previous orders by date."
                        )
                    }

                    item {
                        PreviousOrdersDatePickerField(
                            selectedDate = state.selectedPreviousDate,
                            onDateSelected = viewModel::setPreviousOrdersDate,
                            onClear = viewModel::clearPreviousOrdersDate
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
                                customerName = null,
                                onClick = { viewModel.selectOrder(order) }
                            )
                        }
                    }

                    if (state.selectedPreviousDate != null) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SubtitleText(
                                text = "Previous Orders",
                                color = TextPrimary
                            )
                        }

                        if (visiblePreviousOrders.isEmpty()) {
                            item {
                                EmptyStateCard("No orders found for that date.")
                            }
                        } else {
                            items(visiblePreviousOrders) { order ->
                                CashierOrderListCard(
                                    order = order,
                                    customerName = null,
                                    onClick = { viewModel.selectOrder(order) }
                                )
                            }
                        }

                        if (state.previousOrders.size > state.previousOrdersVisibleCount) {
                            item {
                                PrimaryButton(
                                    text = "Load More",
                                    onClick = viewModel::loadMorePreviousOrders
                                )
                            }
                        }
                    }
                }

                state.selectedOrder?.let { selectedOrder ->
                    val sheetState = rememberModalBottomSheetState(
                        skipPartiallyExpanded = true
                    )
                    ModalBottomSheet(
                        onDismissRequest = { viewModel.closeSelectedOrder() },
                        containerColor = Background,
                        sheetState = sheetState,
                        modifier = Modifier.fillMaxSize(),
                    ) {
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
                    }
                }
            }
        }
    }
}