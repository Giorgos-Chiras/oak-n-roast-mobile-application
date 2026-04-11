package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextSecondary
import com.oaknroast.frontend.utils.formatDateTime

@Composable
fun OrderHistoryCard(
    order: OrderDTO,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedDate = formatDateTime(order.createdAt.toString())

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                BodyText(
                    text = formattedDate
                )

                order.orderStatus?.let { status ->
                    OrderStatusChip(status = status)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BodyText(
                    text = if (order.items.size == 1)
                        "${order.items.size} item"
                    else
                        "${order.items.size} items",
                    color = TextSecondary
                )

                Text(
                    text = "€${"%.2f".format(order.finalAmount ?: 0.0)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = OakOrange
                )
            }
        }
    }
}