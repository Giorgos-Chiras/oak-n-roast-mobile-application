package com.oaknroast.frontend.ui.screens.cashier

import OakHeader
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
import com.oaknroast.frontend.ui.components.cashier.DatePickerField
import com.oaknroast.frontend.ui.components.cashier.PreviousOrdersPhoneSearchField
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersUiState
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersViewModel

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierPreviousOrdersTabScreen(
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

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    OakHeader()

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 28.dp)
                    ) {
                        item {
                            TitleText(
                                text = "Previous Orders",
                                color = OakOrange
                            )
                        }

                        item {
                            SubtitleText(
                                text = "Search previous orders by date or customer phone number."
                            )
                        }

                        item {
                            DatePickerField(
                                selectedDate = state.selectedPreviousDate.orEmpty(),
                                placeholder = "Select date",
                                onDateSelected = { selected ->
                                    viewModel.setPreviousOrdersDate(selected)
                                }
                            )
                        }

                        item {
                            PreviousOrdersPhoneSearchField(
                                onSearchClick = { fullPhone ->
                                    viewModel.setPreviousOrdersPhoneQuery(fullPhone)
                                    viewModel.searchPreviousOrdersByPhone()
                                }
                            )
                        }

                        if (visiblePreviousOrders.isEmpty()) {
                            item {
                                EmptyStateCard("No previous orders found.")
                            }
                        } else {
                            items(items = visiblePreviousOrders) { order ->
                                CashierOrderListCard(
                                    order = order,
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
                        modifier = Modifier.fillMaxSize()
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