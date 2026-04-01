package com.oaknroast.frontend.ui.components.cashier

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.EmptyStateCard
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.orders.OrderDetailsItemCard
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        TitleText(
            text = "Order #${order.id ?: "-"}",
            color = OakOrange
        )

        Spacer(modifier = Modifier.height(12.dp))

        CashierOrderStatusBadge(status = status)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.14f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                SubtitleText(
                    text = customerName ?: "User #${order.userId}",
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                BodyText(
                    text = "Created: ${formatOrderDateTime(order.createdAt)}",
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = OakOrange.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Pickup Time",
                            style = MaterialTheme.typography.labelLarge,
                            color = OakOrange
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = formatPickupTime(order.pickupTime),
                            style = MaterialTheme.typography.headlineMedium,
                            color = OakOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "€${"%.2f".format(order.finalAmount ?: 0.0)}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        SubtitleText(
            text = "Items",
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

        Spacer(modifier = Modifier.height(22.dp))

        when (status.uppercase()) {
            "PENDING" -> {
                PrimaryButton(
                    text = "Accept Order",
                    onClick = onAcceptClick,
                    containerColor = Color(0xFF1E88E5)
                )

                Spacer(modifier = Modifier.height(10.dp))

                SecondaryButton(
                    text = "Cancel Order",
                    onClick = onCancelClick,
                    containerColor = Color(0xFFC62828),
                    contentColor = Color.White
                )
            }

            "PREPARING" -> {
                PrimaryButton(
                    text = "Mark Ready",
                    onClick = onReadyClick,
                    containerColor = Color(0xFF2E7D32)
                )

                Spacer(modifier = Modifier.height(10.dp))

                SecondaryButton(
                    text = "Cancel Order",
                    onClick = onCancelClick,
                    containerColor = Color(0xFFC62828),
                    contentColor = Color.White
                )
            }

            "READY" -> {
                PrimaryButton(
                    text = "Complete Order",
                    onClick = onCompleteClick,
                    containerColor = Color(0xFF2E7D32)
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