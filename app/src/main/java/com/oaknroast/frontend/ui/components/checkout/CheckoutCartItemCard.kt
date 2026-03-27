package com.oaknroast.frontend.ui.components.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.utils.buildImageUrl

@Composable
fun CheckoutCartItemCard(
    item: CartItem,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customizationTotal = item.selectedCustomizations.sumOf { it.price }
    val lineTotal = (item.basePrice + customizationTotal) * item.quantity

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            AsyncImage(
                model = buildImageUrl(item.imagePath),
                contentDescription = item.name,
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
                    text = item.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                SubtitleText(text = "Qty: ${item.quantity}")

                if (item.selectedCustomizations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))

                    item.selectedCustomizations.forEach { customization ->
                        BodyText(
                            text = "• ${customization.name}" +
                                    if (customization.price > 0) {
                                        " (+€${"%.2f".format(customization.price)})"
                                    } else {
                                        ""
                                    }
                        )
                    }
                }

                if (item.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    BodyText(
                        text = "Note: ${item.note}",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "€${"%.2f".format(lineTotal)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                IconButton(
                    onClick = onRemoveClick
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove item",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}