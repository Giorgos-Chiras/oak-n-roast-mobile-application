package com.oaknroast.frontend.ui.components

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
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

    val borderColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFFA726)
        "PREPARING" -> MaterialTheme.colorScheme.primary
        "READY" -> Color(0xFF66BB6A)
        "CANCELLED" -> Color(0xFF880808)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }

    val canCancel = status.uppercase() in setOf("PENDING", "PREPARING")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        ),
        border = BorderStroke(2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            TitleText(text = "Ongoing Order")

            Spacer(modifier = Modifier.height(4.dp))

            SubtitleText(
                text = "Status: $status",
                color = borderColor
            )
            Spacer(modifier = Modifier.height(4.dp))

            SubtitleText(
                text = "Pickup Time: $formattedPickupTime",
                color = MaterialTheme.colorScheme.onBackground
            )


            order.pickupTime?.let {
                Spacer(modifier = Modifier.height(4.dp))
                BodyText(
                    text = "Pickup: ${formatPickupTime(it)}",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onViewOrderClick,
                    modifier = Modifier.weight(1f)
                ) {
                    SubtitleText(
                        text = "View",
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = onCancelOrderClick,
                    enabled = canCancel && !isCancelling,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF880808),
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (isCancelling) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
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