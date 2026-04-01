package com.oaknroast.frontend.ui.components.coupons

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextMuted

@Composable
fun CouponActionCard(
    data: CouponLookupResponse,
    showRedemptionDescription: Boolean,
    modifier: Modifier = Modifier,
    onConfirmUse: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            TitleText(text = data.couponName)

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(text = "Customer: ${data.customerName}")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(text = "Redeemed: ${if (data.redeemed) "Yes" else "No"}")
            Spacer(modifier = Modifier.height(6.dp))
            SubtitleText(text = "Valid: ${if (data.valid) "Yes" else "No"}")
            Spacer(modifier = Modifier.height(6.dp))
            SubtitleText(
                text = "Expiry: ${data.expiryDate ?: "No expiry"}",
                color = TextMuted
            )

            data.description?.takeIf { it.isNotBlank() }?.let {
                Spacer(modifier = Modifier.height(12.dp))
                SubtitleText(text = it)
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!showRedemptionDescription) {
                TitleText(text = "Use this coupon?")

                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(
                    text = "Yes, Use Coupon",
                    onClick = onConfirmUse,
                    enabled = !data.redeemed && data.valid
                )

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryButton(
                    text = "No",
                    onClick = onCancel
                )
            } else {
                TitleText(
                    text = "Redemption Details",
                    color = OakOrange
                )

                Spacer(modifier = Modifier.height(12.dp))

                SubtitleText(text = data.redemptionDescription)

                Spacer(modifier = Modifier.height(16.dp))

                SecondaryButton(
                    text = "Done",
                    onClick = onCancel
                )
            }
        }
    }
}