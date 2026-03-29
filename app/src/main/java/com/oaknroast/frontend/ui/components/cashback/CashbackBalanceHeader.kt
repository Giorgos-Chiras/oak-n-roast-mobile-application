package com.oaknroast.frontend.ui.components.cashback

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.TitleText
import java.math.BigDecimal

@Composable
fun CashbackBalanceHeader(balance: BigDecimal) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            TitleText(
                text = "Current balance",
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            TitleText(
                text = formatEuro(balance)
            )

            Spacer(modifier = Modifier.height(6.dp))

            BodyText(
                text = "Use this when paying in store.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}