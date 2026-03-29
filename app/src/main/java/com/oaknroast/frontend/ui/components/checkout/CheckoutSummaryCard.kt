package com.oaknroast.frontend.ui.components.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*


@Composable
fun CheckoutSummaryCard(
    cartItems: List<CartItem>,
    modifier: Modifier = Modifier
) {
    val total = cartItems.sumOf { item ->
        val customizationTotal = item.selectedCustomizations.sumOf { it.price }
        (item.basePrice + customizationTotal) * item.quantity
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.2.dp, OakOrange.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            TitleText(text = "Order Summary", color = TextPrimary)

            Spacer(modifier = Modifier.height(12.dp))

            cartItems.forEach { item ->
                val lineTotal = (item.basePrice + item.selectedCustomizations.sumOf { it.price }) * item.quantity
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BodyText(
                        text = "${item.quantity}× ${item.name}",
                        modifier = Modifier.weight(1f)
                    )
                    BodyText(
                        text = "€${"%.2f".format(lineTotal)}",
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = BorderMedium, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubtitleText(text = "Total", color = TextSecondary)
                Text(
                    text = "€${"%.2f".format(total)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OakOrange
                )
            }
        }
    }
}