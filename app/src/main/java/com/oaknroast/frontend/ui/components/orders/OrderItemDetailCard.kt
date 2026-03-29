package com.oaknroast.frontend.ui.components.orders

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.oaknroast.frontend.model.OrderDTOs.OrderItemDTO
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.utils.buildImageUrl

@Composable
fun OrderDetailsItemCard(
    item: OrderItemDTO,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        ),
        border = BorderStroke(
            1.2.dp,
            OakOrange.copy(alpha = 0.22f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            AsyncImage(
                model = buildImageUrl(item.imagePath),
                contentDescription = item.menuItemName,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.menuItemName ?: "Item",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                SubtitleText(
                    text = "Qty: ${item.quantity}",
                    color = TextSecondary
                )

                if (item.customizations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))

                    item.customizations.forEach { customization ->
                        BodyText(
                            text = "• $customization",
                            color = TextMuted
                        )
                    }
                }

                if (!item.note.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    BodyText(
                        text = "Note: ${item.note}",
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "€${"%.2f".format(item.price ?: 0.0)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = OakOrange
                )
            }
        }
    }
}