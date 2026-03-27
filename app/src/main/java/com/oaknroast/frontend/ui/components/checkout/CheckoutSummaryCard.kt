package com.oaknroast.frontend.ui.components.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.ui.theme.TextSecondary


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
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        ),
        border = BorderStroke(
            1.2.dp,
            OakOrange.copy(alpha = 0.25f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            TitleText(
                text = "Order Summary",
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SubtitleText(
                    text = "Total",
                    color = TextSecondary
                )
                Text(
                    text = "€${"%.2f".format(total)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = OakOrange
                )
            }
        }
    }
}