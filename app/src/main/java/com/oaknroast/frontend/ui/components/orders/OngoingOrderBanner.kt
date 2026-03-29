package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary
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

    val statusColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFF39C12)
        "PREPARING" -> OakOrange
        "READY" -> Color(0xFF2E7D32)
        "CANCELLED" -> Color(0xFFC62828)
        "COMPLETED" -> TextSecondary
        else -> TextSecondary
    }

    val canCancel = status.uppercase() in setOf("PENDING", "PREPARING")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onViewOrderClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.5.dp, OakOrange.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Coffee,
                    contentDescription = null,
                    tint = OakOrange,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    TitleText(
                        text = "Ongoing Order",
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    BodyText(
                        text = "Tap to view full order details",
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
                ) {
                    BodyText(
                        text = status.lowercase().replaceFirstChar { it.titlecase() },
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column {
                SubtitleText(
                    text = "Pickup Time",
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = formattedPickupTime,
                    style = MaterialTheme.typography.headlineSmall,
                    color = OakOrange
                )
            }

            if (canCancel) {
                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onCancelOrderClick,
                    enabled = !isCancelling,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White,
                        disabledContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.8f)
                    )
                ) {
                    Text(
                        text = if (isCancelling) "Cancelling..." else "Cancel Order",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}