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
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*

@Composable
fun SavedOrderCard(
    savedOrder: SavedOrderDto,
    orderRepository: OrderRepository,
    onViewClick: (OrderDTO) -> Unit,
    onReorderClick: (SavedOrderDto, OrderDTO) -> Unit,
    onDeleteClick: (SavedOrderDto) -> Unit,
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

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = order != null && !isLoadingOrder) {
                order?.let(onViewClick)
            },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.16f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = savedOrder.name,
                        color = OakOrange
                    )

                    Spacer(modifier = Modifier.height(4.dp))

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
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete saved order",
                        tint = if (isDeleting) {
                            OrderCancelled.copy(alpha = 0.4f)
                        } else {
                            OrderCancelled
                        }
                    )
                }
            }

            if (order != null) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = buildString {
                        append(
                            order!!.items.take(2).joinToString(" • ") {
                                "${it.quantity}x ${it.menuItemName ?: "Item"}"
                            }
                        )
                        if (order!!.items.size > 2) {
                            append(" • +${order!!.items.size - 2} more")
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Button(
                    onClick = { onReorderClick(savedOrder, order!!)},
                    enabled = !isReordering,
                    modifier = Modifier.height(36.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OakOrange,
                        contentColor = SurfaceWhite,
                        disabledContainerColor = OakOrange.copy(alpha = 0.45f),
                        disabledContentColor = SurfaceWhite.copy(alpha = 0.75f)
                    )
                ) {
                    Text(
                        text = if (isReordering) "Reordering..." else "Reorder",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = order?.finalAmount?.let { "€${"%.2f".format(it)}" } ?: "—",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OakOrange
                )
            }
        }
    }
}