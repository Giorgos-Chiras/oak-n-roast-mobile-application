package com.oaknroast.frontend.ui.components.orders

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.OrderCancelled
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextSecondary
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

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.5.dp, OakOrange.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = "Ongoing Order",
                        color = OakOrange
                    )
                }

                OrderStatusChip(status = status)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    SubtitleText(
                        text = "Pickup Time",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    TitleText(
                        text = formattedPickupTime,
                        color = OakOrange
                    )
                }

                if (order.finalAmount != null) {
                    TitleText(
                        text = "€${"%.2f".format(order.finalAmount)}",
                        color = OakOrange
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onViewOrderClick)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubtitleText(
                    text = "Tap to view order details",
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (canSave) {
                    Button(
                        onClick = onSaveOrderClick,
                        enabled = !isSavingOrder && !order.isSaved,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (order.isSaved) {
                                Color.Gray.copy(alpha = 0.14f)
                            } else {
                                OakOrange.copy(alpha = 0.12f)
                            },
                            contentColor = if (order.isSaved) {
                                Color.Gray
                            } else {
                                OakOrange
                            },
                            disabledContainerColor = Color.Gray.copy(alpha = 0.14f),
                            disabledContentColor = Color.Gray
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = when {
                                isSavingOrder -> "Saving..."
                                order.isSaved -> "Already Saved"
                                else -> "Save Order"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                if (canCancel) {
                    Button(
                        onClick = onCancelOrderClick,
                        enabled = !isCancelling,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrderCancelled.copy(alpha = 0.12f),
                            contentColor = OrderCancelled,
                            disabledContainerColor = OrderCancelled.copy(alpha = 0.06f),
                            disabledContentColor = OrderCancelled.copy(alpha = 0.4f)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = if (isCancelling) "Cancelling..." else "Cancel Order",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}