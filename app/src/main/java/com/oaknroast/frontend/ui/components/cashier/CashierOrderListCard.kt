package com.oaknroast.frontend.ui.components.cashier

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.orders.OrderStatusChip
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.utils.formatOrderDateTime
import com.oaknroast.frontend.utils.formatPickupTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CashierOrderListCard(
    order: OrderDTO,
    onClick: (() -> Unit)? = null
) {
    val status = order.orderStatus.orEmpty()

    val cardShape = RoundedCornerShape(28.dp)


    val statusColor = when (status.uppercase()) {
        "PENDING" -> OrderPending
        "PREPARING" -> OrderPreparing
        "READY" -> OrderReady
        "CANCELLED" -> OrderCancelled
        "COMPLETED" -> OrderCompleted
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val displayCustomerName = order.userName ?: "Customer"

    val displayPhoneNumber = if (order.phoneNumber != null) {
        formatPhoneNumber(order.phoneNumber)
    } else {
        "No Phone Number"
    }

    val cardModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth().
                graphicsLayer {
                    shape = cardShape
                    clip = true
                }
            .clickable(onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }

    Card(
        modifier = cardModifier,
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(width = 4.dp, height = 52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(statusColor)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    SubtitleText(
                        text = "Order #${order.id ?: "-"}",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    SubtitleText(
                        text = displayCustomerName,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    SubtitleText(
                        text = displayPhoneNumber,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                OrderStatusChip(status = status)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubtitleText(
                    text = "Created ${formatOrderDateTime(order.createdAt)}",
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )

                SubtitleText(
                    text = "€${"%.2f".format(order.finalAmount ?: 0.0)}",
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = statusColor.copy(alpha = 0.10f)
                ),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.16f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {


                    SubtitleText(
                        text = when (order.orderStatus?.uppercase()) {
                            "CANCELLED" -> "Order has been cancelled"
                            "COMPLETED" -> "Order completed"
                            else -> "Pickup Time: "+ formatPickupTime(order.pickupTime)
                        },
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
