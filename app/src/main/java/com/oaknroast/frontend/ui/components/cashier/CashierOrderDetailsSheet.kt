package com.oaknroast.frontend.ui.components.cashier

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.EmptyStateCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.orders.CancelOrderDialog
import com.oaknroast.frontend.ui.components.orders.OrderDetailsItemCard
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OrderCancelled
import com.oaknroast.frontend.ui.theme.OrderPreparing
import com.oaknroast.frontend.ui.theme.OrderReady
import com.oaknroast.frontend.ui.theme.TextPrimary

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

    var waitingForStatus by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(status) {
        val current = status.uppercase()

        if (waitingForStatus != null && current == waitingForStatus) {
            waitingForStatus = null
        }
    }

    val isAcceptLoading = waitingForStatus == "PREPARING"
    val isReadyLoading = waitingForStatus == "READY"
    val isCompleteLoading = waitingForStatus == "COMPLETED"
    val isCancelLoading = waitingForStatus == "CANCELLED"

    if (showCancelConfirmation) {
        CancelOrderDialog(
            onDismiss = { showCancelConfirmation = false },
            onConfirm = {
                showCancelConfirmation = false
                waitingForStatus = "CANCELLED"
                onCancelClick()
            },
            title = "Cancel order",
            message = "Are you sure you want to cancel this order?"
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

        Spacer(modifier = Modifier.height(16.dp))

        CashierOrderListCard(order = order)

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "${order.items.size} item${if (order.items.size == 1) "" else "s"}",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (order.items.isEmpty()) {
            EmptyStateCard("No items found for this order.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    onClick = {
                        waitingForStatus = "PREPARING"
                        onAcceptClick()
                    },
                    containerColor = OrderPreparing,
                    isLoading = isAcceptLoading,
                    enabled = !isAcceptLoading && waitingForStatus == null
                )

                Spacer(modifier = Modifier.height(10.dp))

                SecondaryButton(
                    text = "Cancel Order",
                    onClick = { showCancelConfirmation = true },
                    containerColor = OrderCancelled,
                    contentColor = Color.White,
                    isLoading = isCancelLoading,
                    enabled = !isAcceptLoading && !isCancelLoading && waitingForStatus == null
                )
            }

            "PREPARING" -> {
                PrimaryButton(
                    text = "Mark Ready",
                    onClick = {
                        waitingForStatus = "READY"
                        onReadyClick()
                    },
                    containerColor = OrderReady,
                    isLoading = isReadyLoading,
                    enabled = !isReadyLoading && waitingForStatus == null
                )

                Spacer(modifier = Modifier.height(10.dp))

                SecondaryButton(
                    text = "Cancel Order",
                    onClick = { showCancelConfirmation = true },
                    containerColor = OrderCancelled,
                    contentColor = Color.White,
                    isLoading = isCancelLoading,
                    enabled = !isReadyLoading && !isCancelLoading && waitingForStatus == null
                )
            }

            "READY" -> {
                PrimaryButton(
                    text = "Complete Order",
                    onClick = {
                        waitingForStatus = "COMPLETED"
                        onCompleteClick()
                    },
                    containerColor = OrderReady,
                    isLoading = isCompleteLoading,
                    enabled = !isCompleteLoading && waitingForStatus == null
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
    if (phoneNumber == null) return ""

    if (phoneNumber.startsWith("+357")) {
        return phoneNumber.replace("+357", "")
    }

    if (phoneNumber.startsWith("+30")) {
        return phoneNumber.replace("+30", "+30 ")
    }

    return phoneNumber
}

