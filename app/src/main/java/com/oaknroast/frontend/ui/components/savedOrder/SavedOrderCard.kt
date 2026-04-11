package com.oaknroast.frontend.ui.components.savedOrder

import OrderDTO
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.ui.theme.*

@Composable
fun SavedOrderCard(
    savedOrder: SavedOrderDto,
    orderRepository: OrderRepository,
    onViewClick: (OrderDTO) -> Unit,
    onReorderClick: (SavedOrderDto, OrderDTO) -> Unit,
    onDeleteClick: (SavedOrderDto) -> Unit,
    hasActiveOrder: Boolean = false,
    isReordering: Boolean = false,
    isDeleting: Boolean = false,
    modifier: Modifier = Modifier
) {
    var order by remember(savedOrder.orderId) { mutableStateOf<OrderDTO?>(null) }
    var isLoadingOrder by remember(savedOrder.orderId) { mutableStateOf(true) }

    LaunchedEffect(savedOrder.orderId) {
        isLoadingOrder = true
        orderRepository.getOrderById(savedOrder.orderId)
            .onSuccess { loadedOrder ->
                order = loadedOrder
            }
        isLoadingOrder = false
    }

    val reorderEnabled = order != null && !isLoadingOrder && !isReordering && !hasActiveOrder
    val canOpenDetails = order != null && !isLoadingOrder

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = canOpenDetails) {
                order?.let(onViewClick)
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.14f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = savedOrder.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = OakOrange,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = when {
                            isLoadingOrder -> "Loading order..."
                            order != null -> "${order!!.items.size} item(s)"
                            else -> "Order unavailable"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                IconButton(
                    onClick = { onDeleteClick(savedOrder) },
                    enabled = !isDeleting
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = OrderCancelled
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete saved order",
                            tint = OrderCancelled
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoadingOrder -> {
                    Text(
                        text = "Fetching order details...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                order != null -> {
                    Text(
                        text = buildString {
                            append(
                                order!!.items.take(3).joinToString(" • ") {
                                    "${it.quantity}x ${it.menuItemName ?: "Item"}"
                                }
                            )
                            if (order!!.items.size > 3) {
                                append(" • +${order!!.items.size - 3} more")
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                else -> {
                    Text(
                        text = "This saved order can no longer be loaded.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = order?.finalAmount?.let { "€${"%.2f".format(it)}" } ?: "—",
                        style = MaterialTheme.typography.titleLarge,
                        color = OakOrange
                    )

                    if (hasActiveOrder) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "You already have an active order",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { order?.let(onViewClick) },
                        enabled = canOpenDetails,
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.35f)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OakOrange,
                            disabledContentColor = OakOrange.copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = "View",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = { order?.let { onReorderClick(savedOrder, it) } },
                        enabled = reorderEnabled,
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OakOrange,
                            contentColor = SurfaceWhite,
                            disabledContainerColor = OakOrange.copy(alpha = 0.45f),
                            disabledContentColor = SurfaceWhite.copy(alpha = 0.75f)
                        )
                    ) {
                        Text(
                            text = when {
                                isReordering -> "Reordering..."
                                hasActiveOrder -> "Unavailable"
                                else -> "Reorder"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}