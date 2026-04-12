package com.oaknroast.frontend.ui.screens.account

import OakHeader
import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.cashier.DatePickerField
import com.oaknroast.frontend.ui.components.orders.OrderHistoryCard
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.viewmodel.order.OrderHistoryViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AccountOrderHistoryScreen(
    viewModel: OrderHistoryViewModel,
    onBackClick: () -> Unit,
    onOrderClick: (OrderDTO) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var visibleCount by remember { mutableStateOf(10) }


    LaunchedEffect(uiState.selectedFromDate, uiState.selectedToDate, uiState.orders) {
        visibleCount = 10
    }

    val filteredOrders = remember(
        uiState.orders,
        uiState.selectedFromDate,
        uiState.selectedToDate
    ) {
        uiState.orders
            .filter { order ->
                val orderDate = parseOrderDate(order.createdAt)?.toLocalDate()

                val fromDate = uiState.selectedFromDate.takeIf { it.isNotBlank() }?.let {
                    runCatching { LocalDate.parse(it) }.getOrNull()
                }

                val toDate = uiState.selectedToDate.takeIf { it.isNotBlank() }?.let {
                    runCatching { LocalDate.parse(it) }.getOrNull()
                }

                val matchesFrom = fromDate == null || (orderDate != null && !orderDate.isBefore(fromDate))
                val matchesTo = toDate == null || (orderDate != null && !orderDate.isAfter(toDate))

                matchesFrom && matchesTo
            }
            .sortedByDescending { parseOrderDate(it.createdAt) }
    }

    val visibleOrders = remember(filteredOrders, visibleCount) {
        filteredOrders.take(visibleCount)
    }

    val groupedOrders = remember(visibleOrders) {
        visibleOrders.groupBy { order ->
            formatMonthYear(order.createdAt)
        }
    }

    HandleBackPress(
        onBack = onBackClick
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OakHeader(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            TitleText(text = "Order History")


            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DatePickerField(
                    selectedDate = uiState.selectedFromDate,
                    placeholder = "Start Date",
                    modifier = Modifier.weight(1f),
                    onDateSelected = viewModel::setFromDate
                )

                DatePickerField(
                    selectedDate = uiState.selectedToDate,
                    placeholder = "End Date",
                    modifier = Modifier.weight(1f),
                    onDateSelected = viewModel::setToDate
                )
            }

            if (uiState.selectedFromDate.isNotBlank() || uiState.selectedToDate.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = {
                        viewModel.clearFromDate()
                        viewModel.clearToDate()
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Clear period filter",
                        style = MaterialTheme.typography.labelLarge,
                        color = OakOrange
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        SubtitleText(text = "Loading orders...")
                    }
                }

                uiState.errorMessage != null -> {
                    BodyText(
                        text = uiState.errorMessage ?: "Something went wrong.",
                        color = Color(0xFFD32F2F)
                    )
                }

                filteredOrders.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        SubtitleText(text = "No matching orders found.")
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        groupedOrders.forEach { (monthYear, orders) ->
                            item {
                                TitleText(
                                    text = monthYear,
                                    color = TextPrimary
                                )
                            }

                            items(orders) { order ->
                                OrderHistoryCard(
                                    order = order,
                                    onClick = { onOrderClick(order) }
                                )
                            }

                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        if (visibleCount < filteredOrders.size) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))

                                PrimaryButton(
                                    text = "Load More",
                                    onClick = {
                                        visibleCount += 10
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun parseOrderDate(value: String?): LocalDateTime? {
    if (value.isNullOrBlank()) return null

    return try {
        OffsetDateTime.parse(value).toLocalDateTime()
    } catch (_: Exception) {
        try {
            LocalDateTime.parse(value)
        } catch (_: Exception) {
            null
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatMonthYear(value: String?): String {
    val date = parseOrderDate(value) ?: return "Unknown"

    return date.format(
        DateTimeFormatter.ofPattern("MMMM yyyy")
    )
}