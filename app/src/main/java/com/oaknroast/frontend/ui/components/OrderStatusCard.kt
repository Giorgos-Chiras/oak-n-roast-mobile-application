package com.oaknroast.frontend.ui.components

import OrderDTO
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

    val borderColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFFA726)
        "PREPARING" -> MaterialTheme.colorScheme.primary
        "READY" -> Color(0xFF66BB6A)
        "CANCELLED" -> Color(0xFFB10000)
        "COMPLETED" -> Color(0xFF9E9E9E)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        ),
        border = BorderStroke(2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            TitleText(text = "Current Order")

            Spacer(modifier = Modifier.height(10.dp))

            SubtitleText(
                text = "Status: $status",
                color = borderColor
            )

            Spacer(modifier = Modifier.height(6.dp))

            SubtitleText(
                text = "Pickup Time: $formattedPickupTime",
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            order.finalAmount?.let {
                SubtitleText(
                    text = "Total: €${"%.2f".format(it)}",
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}