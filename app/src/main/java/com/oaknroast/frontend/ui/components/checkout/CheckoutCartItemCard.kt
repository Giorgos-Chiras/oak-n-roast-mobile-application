package com.oaknroast.frontend.ui.components.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.utils.buildImageUrl

@Composable
fun CheckoutCartItemCard(
    item: CartItem,
    onRemoveClick: () -> Unit,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val customizationTotal = item.selectedCustomizations.sumOf { it.price }
    val lineTotal = (item.basePrice + customizationTotal) * item.quantity

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderMedium),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = buildImageUrl(item.imagePath),
                contentDescription = item.name,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Background),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.selectedCustomizations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    item.selectedCustomizations.forEach { customization ->
                        BodyText(
                            text = "• ${customization.name}" +
                                    if (customization.price > 0)
                                        " (+€${"%.2f".format(customization.price)})"
                                    else ""
                        )
                    }
                }

                if (item.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    BodyText(text = "Note: ${item.note}", color = TextSecondary)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quantity controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Decrease / remove
                    Surface(
                        onClick = {
                            if (item.quantity > 1) onQuantityChange(item.quantity - 1)
                            else onRemoveClick()
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = if (item.quantity == 1)
                            MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                        else
                            OakOrange.copy(alpha = 0.1f)
                    ) {
                        Icon(
                            imageVector = if (item.quantity == 1)
                                Icons.Default.Delete
                            else
                                Icons.Default.Remove,
                            contentDescription = if (item.quantity == 1) "Remove" else "Decrease",
                            tint = if (item.quantity == 1)
                                MaterialTheme.colorScheme.error
                            else
                                OakOrange,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(18.dp)
                        )
                    }

                    Text(
                        text = "${item.quantity}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    // Increase
                    Surface(
                        onClick = { onQuantityChange(item.quantity + 1) },
                        shape = RoundedCornerShape(8.dp),
                        color = OakOrange.copy(alpha = 0.1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase",
                            tint = OakOrange,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "€${"%.2f".format(lineTotal)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OakOrange
            )
        }
    }
}