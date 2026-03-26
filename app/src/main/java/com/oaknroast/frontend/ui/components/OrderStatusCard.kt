package com.oaknroast.frontend.ui.components

import OrderDTO
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText

@Composable
fun OrderStatusCard(
    order: OrderDTO,
    formattedPickupTime: String,
    modifier: Modifier = Modifier
) {
    val status = order.orderStatus.orEmpty()

    val statusColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFFA726)
        "PREPARING" -> MaterialTheme.colorScheme.primary
        "READY" -> Color(0xFF66BB6A)
        "CANCELLED" -> Color(0xFFB10000)
        "COMPLETED" -> Color(0xFF9E9E9E)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 10.dp,
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            statusColor.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    TitleText(
                        text = "Current Order",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(statusColor.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        BodyText(
                            text = status.replaceFirstChar { it.uppercase() },
                            color = statusColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                SubtitleText(
                    text = "Pickup Time",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                TitleText(
                    text = formattedPickupTime,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                order.finalAmount?.let {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BodyText(
                            text = "Total",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        SubtitleText(
                            text = "€${"%.2f".format(it)}",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                BodyText(
                    text = when (status.uppercase()) {
                        "PENDING" -> "Your order has been received."
                        "PREPARING" -> "Your order is being prepared."
                        "READY" -> "Your order is ready for pickup."
                        "COMPLETED" -> "Order completed. Enjoy!"
                        "CANCELLED" -> "This order was cancelled."
                        else -> "Order status updated."
                    },
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}