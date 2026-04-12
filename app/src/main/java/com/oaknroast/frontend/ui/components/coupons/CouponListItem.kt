package com.oaknroast.frontend.ui.components.coupons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.UserCouponDTO
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.WhitePrimary
import com.oaknroast.frontend.utils.formatDate
import com.oaknroast.frontend.utils.formatDateTime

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
        "Expired", "Unavailable" -> Color(0xFFC62828)
        else -> Color(0xFF2E7D32)
    }

    val borderColor = when (status) {
        "Available" -> MaterialTheme.colorScheme.primary
        "Expired", "Unavailable" -> Color(0xFFC62828)
        else -> Color(0xFF757575)
    }

    val titleColor = if (isInactive) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.primary
    }

    val textColor = if (isInactive) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val secondaryTextColor = if (isInactive) {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val interactionSource = remember { MutableInteractionSource() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .then(
                if (!isInactive) {
                    Modifier
                        .graphicsLayer {
                            shape = RoundedCornerShape(22.dp)
                            clip = true
                        }
                        .clickable { onClick() }
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TitleText(
                        text = coupon.couponName,
                        color = titleColor
                    )

                    couponDetails?.description?.takeIf { it.isNotBlank() }?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        BodyText(
                            text = it,
                            color = secondaryTextColor
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(WhitePrimary)
                        .border(
                            width = 1.dp,
                            color = statusColor,
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    BodyText(
                        text = status,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                color = borderColor.copy(alpha = 0.35f)
            )

            Spacer(modifier = Modifier.height(12.dp))
            Spacer(modifier = Modifier.height(8.dp))

            if (!coupon.redeemed) {
                DetailRow(
                    label = "Expires",
                    value = formatDate(couponDetails?.expiryDate),
                    valueColor = textColor,
                    labelColor = secondaryTextColor
                )
            }

            if (coupon.redeemedAt != null) {
                Spacer(modifier = Modifier.height(8.dp))
                DetailRow(
                    label = "Redeemed",
                    value = formatDateTime(coupon.redeemedAt),
                    valueColor = textColor,
                    labelColor = secondaryTextColor
                )
            }
        }
    }
}