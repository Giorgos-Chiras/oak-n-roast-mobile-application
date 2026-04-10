package com.oaknroast.frontend.ui.screens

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.ui.components.orders.OrderHistoryCard
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.viewmodel.order.OrderHistoryViewModel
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

    val groupedOrders = remember(uiState.orders) {
        uiState.orders
            .sortedByDescending { parseOrderDate(it.createdAt) }
            .groupBy { order ->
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

                uiState.orders.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        SubtitleText(text = "No orders found yet.")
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