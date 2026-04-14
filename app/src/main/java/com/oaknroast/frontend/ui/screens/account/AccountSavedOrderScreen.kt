package com.oaknroast.frontend.ui.screens.account

import OakHeader
import OrderDTO
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.ui.components.admin.SuccessDialog
import com.oaknroast.frontend.ui.components.savedOrder.SavedOrderCard
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.OrderCancelled
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextSecondary
@Composable
fun AccountSavedOrdersScreen(
    savedOrders: List<SavedOrderDto>,
    orderRepository: OrderRepository,
    isLoading: Boolean,
    errorMessage: String?,
    isDeleting: Boolean = false,
    isReordering: Boolean = false,
    hasActiveOrder: Boolean = false,
    isStoreClosed: Boolean = false,
    showReorderSuccessDialog: Boolean = false,
    reorderSuccessMessage: String = "Saved order reordered successfully.",
    onDismissReorderSuccessDialog: () -> Unit = {},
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

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Quickly reorder your favourites.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            if (hasActiveOrder) {
                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                    )
                ) {
                    Text(
                        text = "You already have an active order. Reordering is disabled until that order is completed.",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (isStoreClosed) {
                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                    )
                ) {
                    Text(
                        text = "The store is currently closed. Ordering is unavailable.",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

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
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = OrderCancelled.copy(alpha = 0.08f)
                            ),
                            border = BorderStroke(1.dp, OrderCancelled.copy(alpha = 0.18f))
                        ) {
                            Text(
                                text = errorMessage,
                                modifier = Modifier.padding(16.dp),
                                color = OrderCancelled,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                savedOrders.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.12f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                TitleText(
                                    text = "No saved orders yet",
                                    color = OakOrange
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Save an order and it will appear here for quick reordering.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                hasActiveOrder = hasActiveOrder,
                                isStoreClosed = isStoreClosed,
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

    if (showReorderSuccessDialog) {
        SuccessDialog(
            title = "Success",
            message = reorderSuccessMessage,
            onDismiss = onDismissReorderSuccessDialog
        )
    }
}