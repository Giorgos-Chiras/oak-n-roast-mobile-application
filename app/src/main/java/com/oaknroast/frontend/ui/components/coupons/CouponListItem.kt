package com.oaknroast.frontend.ui.components.coupons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.utils.formatCouponDateTime
import com.oaknroast.frontend.utils.formatCouponExpiryDate

@Composable
fun CouponListItem(
    coupon: UserCouponDTO,
    couponDetails: CouponDTO?,
    status: String,
    onClick: () -> Unit
) {
    val isInactive = status == "Expired" || status == "Redeemed" || status == "Unavailable"

    val statusColor = when (status) {
        "Redeemed" -> Color(0xFF757575)
        "Expired" -> Color(0xFFD32F2F)
        "Unavailable" -> Color(0xFFD32F2F)
        else -> Color(0xFF2E7D32)
    }

    val borderColor = when (status) {
        "Available" -> MaterialTheme.colorScheme.primary
        else -> statusColor
    }

    val backgroundTint = when (status) {
        "Available" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
        "Expired" -> Color(0xFFD32F2F).copy(alpha = 0.05f)
        "Redeemed" -> Color.Gray.copy(alpha = 0.05f)
        else -> MaterialTheme.colorScheme.surface
    }

    val textColor = if (isInactive) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val secondaryTextColor = if (isInactive) {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = status == "Available") { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundTint
        ),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            // 🔹 Top row (title + status)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = coupon.couponName,
                        color = textColor
                    )

                    couponDetails?.description?.takeIf { it.isNotBlank() }?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        BodyText(
                            text = it,
                            color = secondaryTextColor
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(statusColor.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    BodyText(
                        text = status,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 🔹 Divider
            Divider(
                color = borderColor.copy(alpha = 0.2f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Info section
            DetailRow(
                label = "Type",
                value = couponDetails?.type ?: "N/A",
                valueColor = textColor,
                labelColor = secondaryTextColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            DetailRow(
                label = "Expires",
                value = formatCouponExpiryDate(couponDetails?.expiryDate),
                valueColor = textColor,
                labelColor = secondaryTextColor
            )

            if (coupon.redeemedAt != null) {
                Spacer(modifier = Modifier.height(8.dp))
                DetailRow(
                    label = "Redeemed",
                    value = formatCouponDateTime(coupon.redeemedAt),
                    valueColor = textColor,
                    labelColor = secondaryTextColor
                )
            }
        }
    }
}