package com.oaknroast.frontend.ui.screens.cashier

import OakHeader
import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.EmptyStateCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.cashier.CashierOrderDetailsSheet
import com.oaknroast.frontend.ui.components.cashier.CashierOrderListCard
import com.oaknroast.frontend.ui.components.cashier.PreviousOrderSearchModeSelector
import com.oaknroast.frontend.ui.components.cashier.PreviousOrdersDatePickerField
import com.oaknroast.frontend.ui.components.cashier.PreviousOrdersPhoneSearchField
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersUiState
import com.oaknroast.frontend.viewmodel.cashier.CashierOrdersViewModel
import java.time.LocalDateTime
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items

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
                                text = "Search previous orders by date or phone number."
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
                            PreviousOrdersPhoneSearchField(
                                onPhoneQueryChange = viewModel::setPreviousOrdersPhoneQuery,
                                onSearchClick = viewModel::searchPreviousOrdersByPhone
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