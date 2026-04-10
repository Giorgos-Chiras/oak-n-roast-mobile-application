package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.utils.formatPickupTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OrderStatusCard(
    order: OrderDTO,
    modifier: Modifier = Modifier
) {
    val status = order.orderStatus.orEmpty()

    val formattedPickupTime = formatPickupTime(order.pickupTime)

    val statusColor = when (status.uppercase()) {
        "PENDING" -> OrderPending
        "PREPARING" -> OrderPreparing
        "READY" -> OrderReady
        "CANCELLED" -> OrderCancelled
        "COMPLETED" -> OrderCompleted
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusMessage = when (status.uppercase()) {
        "PENDING" -> "Your order has been received and is waiting to be started."
        "PREPARING" -> "Your order is currently being prepared."
        "READY" -> "Your order is ready for pickup."
        "COMPLETED" -> "Order completed. Enjoy!"
        "CANCELLED" -> "This order was cancelled."
        else -> "Order status updated."
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(
            1.dp,
            statusColor.copy(alpha = 0.18f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = "Current Order",
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    BodyText(
                        text = "Live order progress",
                        color = TextSecondary
                    )
                }

                OrderStatusChip(status = status)
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SubtitleText(
                    text = "Pickup Time",
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = formattedPickupTime,
                    style = MaterialTheme.typography.headlineMedium,
                    color = statusColor
                )
            }

            order.finalAmount?.let {
                Spacer(modifier = Modifier.height(18.dp))

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SubtitleText(
                        text = "Total",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    SubtitleText(
                        text = "€${"%.2f".format(it)}",
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = statusColor.copy(alpha = 0.08f)
                ),
                border = BorderStroke(
                    1.dp,
                    statusColor.copy(alpha = 0.14f)
                )
            ) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }
}