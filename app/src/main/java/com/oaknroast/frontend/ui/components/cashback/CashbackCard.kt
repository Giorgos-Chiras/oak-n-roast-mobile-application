package com.oaknroast.frontend.ui.components.cashback

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackUiState
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextSecondary
import java.math.BigDecimal
import java.text.DecimalFormat

@Composable
fun CashbackCard(
    cashbackUiState: CashbackUiState,
    onClick: () -> Unit,
    onRetry: () -> Unit = {}
) {

    val cardShape = RoundedCornerShape(30.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                shape = cardShape
                clip = true
            }
            .clickable { onClick() },
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.5.dp, OakOrange.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            when (cashbackUiState) {
                CashbackUiState.Idle,
                CashbackUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TitleText(
                            text = "Cashback Balance",
                            color = OakOrange.copy(alpha = 0.75f)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        TitleText(
                            text = "€0.00",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        BodyText(
                            text = "Tap to view details",
                            color = TextSecondary.copy(alpha = 0.75f)
                        )
                    }
                }

                is CashbackUiState.Success -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TitleText(
                            text = "Cashback Balance",
                            color = OakOrange
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        TitleText(
                            text = formatEuro(cashbackUiState.account.balance),
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        BodyText(
                            text = "Tap to view details",
                            color = TextSecondary
                        )
                    }
                }

                is CashbackUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SubtitleText(
                            text = "Cashback Balance",
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = cashbackUiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(
                            onClick = onRetry,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.error.copy(alpha = 0.24f)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Retry",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
fun formatEuro(amount: BigDecimal): String {
    val formatter = DecimalFormat("0.00")
    return "€${formatter.format(amount)}"
}