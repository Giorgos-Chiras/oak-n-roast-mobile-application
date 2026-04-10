package com.oaknroast.frontend.ui.screens

import OakHeader
import OrderDTO
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.ui.components.savedOrder.SavedOrderCard
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OrderCancelled

@Composable
fun AccountSavedOrdersScreen(
    savedOrders: List<SavedOrderDto>,
    orderRepository: OrderRepository,
    isLoading: Boolean,
    errorMessage: String?,
    isDeleting: Boolean = false,
    isReordering: Boolean = false,
    onBackClick: () -> Unit,
    onViewClick: (SavedOrderDto, OrderDTO) -> Unit,
    onReorderClick: (SavedOrderDto, OrderDTO) -> Unit,
    onDeleteClick: (SavedOrderDto) -> Unit
) {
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
            TitleText(text = "Saved Orders")

            Spacer(modifier = Modifier.height(20.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                !errorMessage.isNullOrBlank() -> {
                    Text(
                        text = errorMessage,
                        color = OrderCancelled,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                savedOrders.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        SubtitleText(text = "You have no saved orders yet.")
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        savedOrders.forEach { savedOrder ->
                            SavedOrderCard(
                                savedOrder = savedOrder,
                                orderRepository = orderRepository,
                                onViewClick = { order ->
                                    onViewClick(savedOrder, order)
                                },
                                onReorderClick = { clickedSavedOrder, order ->
                                    onReorderClick(clickedSavedOrder, order)
                                },
                                onDeleteClick = onDeleteClick,
                                isDeleting = isDeleting,
                                isReordering = isReordering
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}