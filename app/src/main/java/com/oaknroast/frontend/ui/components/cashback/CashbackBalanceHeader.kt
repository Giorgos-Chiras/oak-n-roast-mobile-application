package com.oaknroast.frontend.ui.components.cashback

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import java.math.BigDecimal

@Composable
fun CashbackBalanceHeader(balance: BigDecimal) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SubtitleText("Current balance")
            Spacer(modifier = Modifier.height(8.dp))
            TitleText(
                text = formatEuro(balance),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(6.dp))
            BodyText("Use this when paying in store.")
        }
    }
}