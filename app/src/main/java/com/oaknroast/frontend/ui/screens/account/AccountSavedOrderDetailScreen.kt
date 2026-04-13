package com.oaknroast.frontend.ui.screens.account

import OakHeader
import OrderDTO
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.orders.OrderDetailsItemCard
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextSecondary

@Composable
fun AccountSavedOrderDetailsScreen(
    savedOrder: SavedOrderDto,
    order: OrderDTO,
    onBackClick: () -> Unit,
    onReorderClick: () -> Unit,
    onDeleteClick: () -> Unit,
    isReordering: Boolean = false,
    isDeleting: Boolean = false,
    hasActiveOrder: Boolean = false,
    isStoreClosed: Boolean = false
) {
    val actionsAvailable = !hasActiveOrder && !isStoreClosed
    val reorderEnabled = actionsAvailable && !isReordering
    val deleteEnabled = actionsAvailable && !isDeleting

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OakHeader(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            TitleText(
                text = savedOrder.name,
                color = OakOrange
            )

            Spacer(modifier = Modifier.height(6.dp))

            SubtitleText(
                text = "Saved order details",
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            order.items.forEach { item ->
                OrderDetailsItemCard(item = item)
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SubtitleText(
                            text = "Total Cost",
                            color = TextSecondary
                        )

                        TitleText(
                            text = "€${"%.2f".format(order.finalAmount ?: 0.0)}",
                            color = OakOrange
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = if (isDeleting) "Deleting..."
                    else "Delete",
                    onClick = onDeleteClick,
                    enabled = deleteEnabled,
                    modifier = Modifier.weight(1f)
                )

                PrimaryButton(
                    text = if (isReordering) "Reordering..."
                    else if (!actionsAvailable) "Unavailable"
                    else "Reorder",
                    onClick = onReorderClick,
                    enabled = reorderEnabled,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}