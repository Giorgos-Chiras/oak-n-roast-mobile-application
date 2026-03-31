package com.oaknroast.frontend.ui.components.coupons

import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextMuted

@Composable
fun CouponLookupCard(
    data: CouponLookupResponse,
    modifier: Modifier = Modifier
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
            Spacer(modifier = Modifier.height(6.dp))

            SubtitleText(text = "Redeemed: ${if (data.redeemed) "Yes" else "No"}")
            Spacer(modifier = Modifier.height(6.dp))

            SubtitleText(text = "Valid: ${if (data.valid) "Yes" else "No"}")
            Spacer(modifier = Modifier.height(6.dp))

            SubtitleText(
                text = "Expiry: ${data.expiryDate ?: "No expiry"}",
                color = TextMuted
            )

            data.description?.takeIf { it.isNotBlank() }?.let {
                Spacer(modifier = Modifier.height(10.dp))
                SubtitleText(text = it)
            }

            Spacer(modifier = Modifier.height(10.dp))

            TitleText(
                text = data.redemptionDescription,
                color = OakOrange
            )
        }
    }
}