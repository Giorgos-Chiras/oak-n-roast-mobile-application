package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.OrderCancelled
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.utils.formatPickupTime


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OngoingOrderBanner(
    order: OrderDTO,
    onViewOrderClick: () -> Unit,
    onCancelOrderClick: () -> Unit,
    onSaveOrderClick: () -> Unit,
    isCancelling: Boolean = false,
    isSavingOrder: Boolean = false,
    modifier: Modifier = Modifier
) {
    val formattedPickupTime = formatPickupTime(order.pickupTime)
    val status = order.orderStatus.orEmpty()
    val canCancel = status.uppercase() in setOf("PENDING", "PREPARING")
    val canSave = status.uppercase() != "CANCELLED" && !order.isSaved

    val cardShape = RoundedCornerShape(28.dp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onViewOrderClick),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        ),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 10.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = OakOrange,
                                modifier = Modifier.size(18.dp)
                            )

                            Text(
                                text = "Ongoing Order",
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = MaterialTheme.typography.titleLarge.fontSize * 0.9f
                                )
                            )
                        }

                        OrderStatusChip(status = status)
                    }
                }

                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = OakOrange,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = OakOrange.copy(alpha = 0.08f)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OrderInfoBlock(
                    modifier = Modifier.weight(1f),
                    label = "Pickup",
                    value = formattedPickupTime,
                    valueColor = OakOrange
                )

                if (order.finalAmount != null) {
                    OrderInfoBlock(
                        modifier = Modifier.weight(1f),
                        label = "Total",
                        value = "€${"%.2f".format(order.finalAmount)}",
                        valueColor = OakOrange
                    )
                }
            }

            if (canSave || canCancel) {
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (canSave) {
                        BannerActionButton(
                            modifier = Modifier.weight(1f),
                            text = if (order.isSaved) {
                                "Saved"
                            } else if (isSavingOrder) {
                                "Saving..."
                            } else {
                                "Save order"
                            },
                            icon = if (order.isSaved) {
                                Icons.Outlined.Bookmark
                            } else {
                                Icons.Outlined.BookmarkBorder
                            },
                            onClick = onSaveOrderClick,
                            enabled = !isSavingOrder && !order.isSaved,
                            containerColor = OakOrange.copy(alpha = 0.10f),
                            contentColor = OakOrange,
                            borderColor = OakOrange.copy(alpha = 0.14f)
                        )
                    }

                    if (canCancel) {
                        BannerActionButton(
                            modifier = Modifier.weight(1f),
                            text = if (isCancelling) "Cancelling..." else "Cancel order",
                            icon = Icons.Outlined.Cancel,
                            onClick = onCancelOrderClick,
                            enabled = !isCancelling,
                            containerColor = OrderCancelled.copy(alpha = 0.08f),
                            contentColor = OrderCancelled,
                            borderColor = OrderCancelled.copy(alpha = 0.14f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderInfoBlock(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                color = OakOrange.copy(alpha = 0.12f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = Color.Black,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = MaterialTheme.typography.titleLarge.fontSize * 0.9f
            )
        )

        Text(
            text = value,
            color = valueColor,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = MaterialTheme.typography.titleLarge.fontSize * 0.9f
            )
        )
    }
}

@Composable
private fun BannerActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (enabled) containerColor else Color.Gray.copy(alpha = 0.08f),
        border = BorderStroke(
            1.dp,
            if (enabled) borderColor else Color.Gray.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = if (enabled) contentColor else Color.Gray,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            BodyText(
                text = text,
                color = if (enabled) contentColor else Color.Gray
            )
        }
    }
}
