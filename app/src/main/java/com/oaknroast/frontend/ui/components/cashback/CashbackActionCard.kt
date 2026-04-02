package com.oaknroast.frontend.ui.components.cashback

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackLookupResponse
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
fun CashbackActionCard(
    data: CashbackLookupResponse,
    modifier: Modifier = Modifier,
    onEarnClick: suspend (BigDecimal) -> Result<String>,
    onRedeemClick: suspend (BigDecimal) -> Result<BigDecimal>,
    isLoading: Boolean = false
) {
    var orderAmount by rememberSaveable { mutableStateOf("") }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var redeemedAmountMessage by remember { mutableStateOf<String?>(null) }

    val parsedAmount = orderAmount.toBigDecimalOrNull()
    val canSubmit = parsedAmount != null && parsedAmount > BigDecimal.ZERO && !isLoading

    val scope = rememberCoroutineScope()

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
                text = "Available Balance",
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(4.dp))

            TitleText(
                text = "€${data.availableBalance}",
                color = OakOrange
            )

            Spacer(modifier = Modifier.height(20.dp))

            TextField(
                value = orderAmount,
                onValueChange = { input ->
                    val cleaned = input
                        .filter { it.isDigit() || it == '.' }
                        .let { value ->
                            val firstDotIndex = value.indexOf('.')
                            if (firstDotIndex == -1) value
                            else {
                                value.substring(0, firstDotIndex + 1) +
                                        value.substring(firstDotIndex + 1).replace(".", "")
                            }
                        }

                    orderAmount = cleaned
                    successMessage = null
                    redeemedAmountMessage = null
                },
                label = "Purchase amount",
                placeholder = "0.00",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )

            successMessage?.let {
                Spacer(modifier = Modifier.height(12.dp))
                SubtitleText(
                    text = it,
                    color = OakOrange
                )
            }

            redeemedAmountMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                SubtitleText(
                    text = it,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = if (isLoading) "Please wait..." else "Earn Cashback",
                onClick = {
                    parsedAmount?.let { amount ->
                        scope.launch {
                            onEarnClick(amount)
                                .onSuccess { message ->
                                    successMessage = message
                                    redeemedAmountMessage = null
                                    orderAmount = ""
                                }
                        }
                    }
                },
                enabled = canSubmit
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Redeem Cashback",
                onClick = {
                    parsedAmount?.let { amount ->
                        scope.launch {
                            onRedeemClick(amount)
                                .onSuccess { redeemedAmount ->
                                    successMessage = "Cashback redeemed successfully"
                                    redeemedAmountMessage =
                                        "Redeemed: €${redeemedAmount.setScale(2, java.math.RoundingMode.HALF_UP)}"
                                    orderAmount = ""
                                }
                        }
                    }
                },
                enabled = canSubmit
            )
        }
    }
}