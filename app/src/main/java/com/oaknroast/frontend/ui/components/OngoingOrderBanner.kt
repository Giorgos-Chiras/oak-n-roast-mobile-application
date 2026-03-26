package com.oaknroast.frontend.ui.components

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    onCancelOrderClick: () -> Unit,
    isCancelling: Boolean = false,
    modifier: Modifier = Modifier
) {
    val formattedPickupTime = formatPickupTime(order.pickupTime)
    val status = order.orderStatus.orEmpty()

    val statusColor = when (status.uppercase()) {
        "PENDING" -> Color(0xFFF39C12)
        "PREPARING" -> MaterialTheme.colorScheme.primary
        "READY" -> Color(0xFF2E7D32)
        "CANCELLED" -> Color(0xFFC62828)
        "COMPLETED" -> Color(0xFF757575)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusBackground = when (status.uppercase()) {
        "PENDING" -> Color(0xFFFFF3E0)
        "PREPARING" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        "READY" -> Color(0xFFE8F5E9)
        "CANCELLED" -> Color(0xFFFFEBEE)
        "COMPLETED" -> Color(0xFFF2F2F2)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val canCancel = status.uppercase() in setOf("PENDING", "PREPARING")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onViewOrderClick() },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Coffee,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = "Ongoing Order",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    BodyText(
                        text = "Tap to view full order details",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(statusBackground)
                        .border(
                            width = 1.dp,
                            color = statusColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    BodyText(
                        text = status.lowercase().replaceFirstChar { it.titlecase() },
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    SubtitleText(
                        text = "Pickup Time",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    TitleText(
                        text = formattedPickupTime,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (canCancel) {
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onCancelOrderClick,
                    enabled = !isCancelling,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8E2C1C),
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = Color(0xFF8E2C1C).copy(alpha = 0.45f),
                        disabledContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        disabledElevation = 0.dp
                    )
                ) {
                    if (isCancelling) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        SubtitleText(
                            text = "Cancel Order",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}