package com.oaknroast.frontend.ui.components.cashback

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 26.dp),
            contentAlignment = Alignment.Center
        ) {
            when (cashbackUiState) {
                CashbackUiState.Idle,
                CashbackUiState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "€0.00",
                            style = MaterialTheme.typography.displaySmall,
                            color = OakOrange.copy(alpha = 0.65f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        BodyText(
                            text = "Tap to view more details",
                            color = TextSecondary
                        )
                    }
                }

                is CashbackUiState.Success -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formatEuro(cashbackUiState.account.balance),
                            style = MaterialTheme.typography.displaySmall,
                            color = OakOrange
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        BodyText(
                            text = "Tap to view more details",
                            color = TextSecondary
                        )
                    }
                }

                is CashbackUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BodyText(
                            text = cashbackUiState.message,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        TextButton(onClick = onRetry) {
                            Text("Retry")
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