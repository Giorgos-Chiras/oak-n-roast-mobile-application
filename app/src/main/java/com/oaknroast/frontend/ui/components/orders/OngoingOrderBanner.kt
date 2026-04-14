package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*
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

    val cardShape = RoundedCornerShape(22.dp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onViewOrderClick),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.5.dp, OakOrange.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    TitleText(
                        text = "Ongoing Order",
                        color = TextPrimary
                    )
                    OrderStatusChip(status = status)
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = OakOrange.copy(alpha = 0.08f)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        SubtitleText(
                            text = "PICKUP",
                            color = TextSecondary.copy(alpha = 0.5f)
                        )
                        TitleText(
                            text = formattedPickupTime,
                            color = OakOrange
                        )
                    }

                    if (order.finalAmount != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            SubtitleText(
                                text = "TOTAL",
                                color = TextSecondary.copy(alpha = 0.5f)
                            )
                            TitleText(
                                text = "€${"%.2f".format(order.finalAmount)}",
                                color = OakOrange
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(OakOrange.copy(alpha = 0.08f))
                        .border(
                            1.5.dp,
                            OakOrange.copy(alpha = 0.15f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = OakOrange,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (canSave) {
                    CircularBannerAction(
                        onClick = onSaveOrderClick,
                        enabled = !isSavingOrder && !order.isSaved,
                        icon = if (order.isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        label = if (order.isSaved) "Saved" else "Save",
                        activeColor = OakOrange
                    )
                }

                if (canCancel) {
                    CircularBannerAction(
                        onClick = onCancelOrderClick,
                        enabled = !isCancelling,
                        icon = Icons.Outlined.Cancel,
                        label = if (isCancelling) "..." else "Cancel",
                        activeColor = OrderCancelled
                    )
                }
            }
        }
    }
}

@Composable
private fun CircularBannerAction(
    onClick: () -> Unit,
    enabled: Boolean,
    icon: ImageVector,
    label: String,
    activeColor: Color
) {
    val tint = if (enabled) activeColor else Color.Gray
    val borderColor = if (enabled) activeColor.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f)
    val backgroundColor = if (enabled) activeColor.copy(alpha = 0.08f) else Color.Gray.copy(alpha = 0.08f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(backgroundColor)
                .border(1.5.dp, borderColor, CircleShape)
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }

        BodyText(
            text = label,
            color = tint
        )
    }
}

