package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary

@Composable
fun OrderStatusCard(
    order: OrderDTO,
    formattedPickupTime: String,
    modifier: Modifier = Modifier
) {
    val status = order.orderStatus.orEmpty()

    val statusColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFF39C12)
        "PREPARING" -> MaterialTheme.colorScheme.primary
        "READY" -> Color(0xFF2E7D32)
        "CANCELLED" -> Color(0xFFC62828)
        "COMPLETED" -> Color(0xFF757575)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusLabel = status.lowercase().replaceFirstChar { it.titlecase() }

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
            MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = "Current Order",
                        color = OakOrange
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    BodyText(
                        text = "Live order progress",
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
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
                    color = MaterialTheme.colorScheme.primary
                )
            }

            order.finalAmount?.let {
                Spacer(modifier = Modifier.height(18.dp))

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BodyText(
                        text = "Total",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "€${"%.2f".format(it)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BodyText(
                text = statusMessage,
                color = TextSecondary
            )
        }
    }
}