package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
        "PENDING" -> Color(0xFFF39C12)
        "PREPARING" -> MaterialTheme.colorScheme.primary
        "READY" -> Color(0xFF2E7D32)
        "CANCELLED" -> Color(0xFFC62828)
        "COMPLETED" -> Color(0xFF757575)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusBackground = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFFF3E0)
        "PREPARING" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        "READY" -> Color(0xFFE8F5E9)
        "CANCELLED" -> Color(0xFFFFEBEE)
        "COMPLETED" -> Color(0xFFF2F2F2)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val accentBackground = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFFFAF3)
        "PREPARING" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
        "READY" -> Color(0xFFF4FBF4)
        "CANCELLED" -> Color(0xFFFFF7F7)
        "COMPLETED" -> Color(0xFFF8F8F8)
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = accentBackground,
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = statusBackground
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = "Current Order",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    BodyText(
                        text = "Live order progress",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(statusBackground)
                        .border(
                            width = 1.dp,
                            color = statusColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    BodyText(
                        text = status.lowercase().replaceFirstChar { it.titlecase() },
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    SubtitleText(
                        text = "Pickup Time",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    TitleText(
                        text = formattedPickupTime,
                        color = MaterialTheme.colorScheme.primary
                    )

                    order.finalAmount?.let {
                        Spacer(modifier = Modifier.height(14.dp))

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BodyText(
                                text = "Total",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            SubtitleText(
                                text = "€${"%.2f".format(it)}",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            BodyText(
                text = when (status.uppercase()) {
                    "PENDING" -> "Your order has been received and is waiting to be started."
                    "PREPARING" -> "Your order is currently being prepared."
                    "READY" -> "Your order is ready for pickup."
                    "COMPLETED" -> "Order completed. Enjoy!"
                    "CANCELLED" -> "This order was cancelled."
                    else -> "Order status updated."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}