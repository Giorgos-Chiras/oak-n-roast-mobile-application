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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary
import com.oaknroast.frontend.utils.formatOrderDateTime
import com.oaknroast.frontend.utils.formatPickupTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CashierOrderListCard(
    order: OrderDTO,
    customerName: String? = null,
    onClick: () -> Unit
) {
    val status = order.orderStatus.orEmpty()

    val accentColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFF39C12)
        "PREPARING" -> Color(0xFF1E88E5)
        "READY" -> Color(0xFF2E7D32)
        "CANCELLED" -> Color(0xFFC62828)
        "COMPLETED" -> Color(0xFF757575)
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(140.dp)
                    .background(accentColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SubtitleText(
                        text = "Order #${order.id ?: "-"}",
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    CashierOrderStatusBadge(status = status)
                }

                Spacer(modifier = Modifier.height(8.dp))

                SubtitleText(
                    text = customerName ?: "User #${order.userId}",
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                BodyText(
                    text = "Created: ${formatOrderDateTime(order.createdAt)}",
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = OakOrange.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pickup",
                            style = MaterialTheme.typography.labelLarge,
                            color = OakOrange
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = formatPickupTime(order.pickupTime),
                            style = MaterialTheme.typography.titleLarge,
                            color = OakOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "€${"%.2f".format(order.finalAmount ?: 0.0)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }
    }
}