package com.oaknroast.frontend.ui.components.cashier

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.EmptyStateCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.orders.OrderDetailsItemCard
import com.oaknroast.frontend.ui.components.orders.OrderStatusChip
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.utils.formatOrderDateTime
import com.oaknroast.frontend.utils.formatPickupTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CashierOrderDetailsSheet(
    order: OrderDTO,
    customerName: String? = null,
    onAcceptClick: () -> Unit,
    onReadyClick: () -> Unit,
    onCompleteClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val status = order.orderStatus.orEmpty()
    var showCancelConfirmation by remember { mutableStateOf(false) }

    val statusColor = when (status.uppercase()) {
        "PENDING" -> OrderPending
        "PREPARING" -> OrderPreparing
        "READY" -> OrderReady
        "CANCELLED" -> OrderCancelled
        "COMPLETED" -> OrderCompleted
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val displayCustomerName = customerName
        ?: order.userName
        ?: "Customer"

    val displayPhoneNumber = if (order.phoneNumber != null) {
        formatPhoneNumber(order.phoneNumber)
    } else {
        "No Phone Number"
    }

    if (showCancelConfirmation) {
        AlertDialog(
            onDismissRequest = { showCancelConfirmation = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Cancel order?",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to cancel Order #${order.id ?: "-"}? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelConfirmation = false
                        onCancelClick()
                    }
                ) {
                    Text(
                        text = "Yes, cancel",
                        color = OrderCancelled
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCancelConfirmation = false }
                ) {
                    Text(
                        text = "Keep order",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        TitleText(
            text = "Order #${order.id ?: "-"}",
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        OrderStatusChip(status = status)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.30f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = displayCustomerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    Text(
                        text = displayPhoneNumber,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Text(
                        text = "Created ${formatOrderDateTime(order.createdAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = statusColor.copy(alpha = 0.16f)
                    ),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.32f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pickup Time",
                                style = MaterialTheme.typography.labelLarge,
                                color = statusColor
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            TitleText(
                                text = formatPickupTime(order.pickupTime),
                                color = TextPrimary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "€${"%.2f".format(order.finalAmount ?: 0.0)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                    }

                    Text(
                        text = "${order.items.size} item${if (order.items.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Items",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (order.items.isEmpty()) {
            EmptyStateCard("No items found for this order.")
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                order.items.forEach { item ->
                    OrderDetailsItemCard(item = item)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (status.uppercase()) {
            "PENDING" -> {
                PrimaryButton(
                    text = "Accept Order",
                    onClick = onAcceptClick,
                    containerColor = OrderPreparing
                )

                Spacer(modifier = Modifier.height(10.dp))

                SecondaryButton(
                    text = "Cancel Order",
                    onClick = { showCancelConfirmation = true },
                    containerColor = OrderCancelled,
                    contentColor = Color.White
                )
            }

            "PREPARING" -> {
                PrimaryButton(
                    text = "Mark Ready",
                    onClick = onReadyClick,
                    containerColor = OrderReady
                )

                Spacer(modifier = Modifier.height(10.dp))

                SecondaryButton(
                    text = "Cancel Order",
                    onClick = { showCancelConfirmation = true },
                    containerColor = OrderCancelled,
                    contentColor = Color.White
                )
            }

            "READY" -> {
                PrimaryButton(
                    text = "Complete Order",
                    onClick = onCompleteClick,
                    containerColor = OrderReady
                )
            }

            "COMPLETED" -> {
                SecondaryButton(
                    text = "Completed",
                    onClick = {},
                    enabled = false
                )
            }

            "CANCELLED" -> {
                SecondaryButton(
                    text = "Cancelled",
                    onClick = {},
                    enabled = false
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

fun formatPhoneNumber(phoneNumber: String?): String {

    if(phoneNumber == null) return ""

    if(phoneNumber.startsWith("+357")){

            return phoneNumber.replace("+357","")
        }

    if(phoneNumber.startsWith("+30")){
        return phoneNumber.replace("+30", "+30 ")
    }

    return phoneNumber
}


