package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.utils.formatPickupTime

@RequiresApi(Build.VERSION_CODES.O)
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
    val canCancel = status.uppercase() in setOf("PENDING", "PREPARING")

    val accentColor = when (status.uppercase()) {
        "PENDING" -> OrderPending
        "PREPARING" -> OrderPreparing
        "READY" -> OrderReady
        "CANCELLED" -> OrderCancelled
        "COMPLETED" -> OrderCompleted
        else -> OakOrange
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onViewOrderClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.5.dp, OakOrange.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = "Ongoing Order",
                        color = OakOrange,
                    )

                }

                OrderStatusChip(status = status)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    SubtitleText(
                        text = "Pickup Time",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    TitleText(
                        text = formattedPickupTime,
                        color = OakOrange
                    )
                }

                if (order.finalAmount != null) {
                    TitleText(
                        text = "€${"%.2f".format(order.finalAmount)}",
                        color = OakOrange
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubtitleText(
                    text = "Tap to view order details",
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )

                if (canCancel) {
                    Button(
                        onClick = onCancelOrderClick,
                        enabled = !isCancelling,
                        modifier = Modifier
                            .width(150.dp)
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrderCancelled.copy(alpha = 0.12f),
                            contentColor = OrderCancelled,
                            disabledContainerColor = OrderCancelled.copy(alpha = 0.06f),
                            disabledContentColor = OrderCancelled.copy(alpha = 0.4f)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = if (isCancelling) "Cancelling..." else "Cancel Order",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                }
            }
        }
    }
}