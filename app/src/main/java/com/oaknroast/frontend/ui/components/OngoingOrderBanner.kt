package com.oaknroast.frontend.ui.components

import OrderDTO
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
import com.oaknroast.frontend.utils.formatPickupTime

@Composable
fun OngoingOrderBanner(
    order: OrderDTO,
    onViewOrderClick: () -> Unit,
    onCancelOrderClick: () -> Unit,
    isCancelling: Boolean = false,
    modifier: Modifier = Modifier
) {
    val formattedPickupTime = formatPickupTime(order.pickupTime)
    val status = order.orderStatus.orEmpty()

    val statusColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFFA726)
        "PREPARING" -> MaterialTheme.colorScheme.primary
        "READY" -> Color(0xFF66BB6A)
        "CANCELLED" -> Color(0xFF880808)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    }

    val canCancel = status.uppercase() in setOf("PENDING", "PREPARING")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onViewOrderClick() },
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

                    TitleText("Ongoing Order")

                    Spacer(modifier = Modifier.weight(1f))

                    // Status pill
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

                SubtitleText("Pickup Time")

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

                BodyText(
                    text = "Tap to view full order details",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (canCancel) {
                    Button(
                        onClick = onCancelOrderClick,
                        enabled = !isCancelling,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF880808),
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (isCancelling) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            SubtitleText(
                                text = "Cancel Order",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}