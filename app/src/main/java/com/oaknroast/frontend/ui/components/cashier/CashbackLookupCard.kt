package com.oaknroast.frontend.ui.components.cashier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackLookupResponse
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextMuted

@Composable
fun CashbackLookupCard(
    data: CashbackLookupResponse,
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
            TitleText(text = data.customerName)

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(text = "Phone: ${data.phoneNumber}")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(
                text = "Balance",
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(4.dp))

            TitleText(
                text = "€${data.availableBalance}",
                color = OakOrange
            )
        }
    }
}