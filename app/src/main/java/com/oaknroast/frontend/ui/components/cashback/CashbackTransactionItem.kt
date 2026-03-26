package com.oaknroast.frontend.ui.components.cashback

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackTransactionResponse
import com.oaknroast.frontend.ui.components.AppBackground
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText

@Composable
fun CashbackTransactionItem(
    transaction: CashbackTransactionResponse
) {
    val isEarned = transaction.type.equals("EARN", ignoreCase = true)

    val typeColor = if (isEarned) {
        Color(0xFF2E7D32)
    } else {
        Color(0xFFC62828)
    }

    val typeLabel = if (isEarned) "Earned" else "Redeemed"
    AppBackground {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )        )
        {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(typeColor.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        BodyText(
                            text = typeLabel,
                            color = typeColor
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    SubtitleText(
                        text = formatEuro(transaction.amount),
                        color = typeColor
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                BodyText(
                    text = "Date: ${formatTransactionDate(transaction.createdAt)}"
                )
            }
        }
    }
}

fun formatTransactionDate(raw: String): String {
    return raw.replace("T", " ").substringBefore(".")
}