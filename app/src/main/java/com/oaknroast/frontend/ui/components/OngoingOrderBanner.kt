package com.oaknroast.frontend.ui.components

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
    modifier: Modifier = Modifier
) {
    val status = order.orderStatus.orEmpty()

    val borderColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFFA726)
        "PREPARING" -> MaterialTheme.colorScheme.primary
        "CANCELLED" -> Color(0xFFB10000)
        "READY" -> Color(0xFF66BB6A)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        ),
        border = BorderStroke(2.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TitleText(text = "Ongoing Order")
                Spacer(modifier = Modifier.height(4.dp))
                SubtitleText(
                    text = "Status: $status",
                    color = borderColor
                )

                order.pickupTime?.let {
                    BodyText(
                        text = "Pickup: ${formatPickupTime(it)}",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }

            TextButton(onClick = onViewOrderClick) {
                SubtitleText(
                    text = "View",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}