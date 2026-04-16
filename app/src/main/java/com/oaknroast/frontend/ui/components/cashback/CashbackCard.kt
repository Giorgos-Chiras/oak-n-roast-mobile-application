package com.oaknroast.frontend.ui.components.cashback

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackUiState
import com.oaknroast.frontend.ui.theme.OakOrange
import java.math.BigDecimal
import java.text.DecimalFormat

@Composable
fun CashbackCard(
    cashbackUiState: CashbackUiState,
    onClick: () -> Unit,
    onRetry: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        OakOrange,
                        OakOrange.copy(alpha = 0.88f),
                        Color(0xFFB85C38)
                    )
                )
            )
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .align(Alignment.TopEnd)
                .offset(x = 34.dp, y = (-18).dp)
                .background(
                    Color.White.copy(alpha = 0.06f),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(90.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-24).dp, y = 24.dp)
                .background(
                    Color.White.copy(alpha = 0.05f),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.18f)
            ) {
                Text(
                    text = "Cashback",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (cashbackUiState) {
                CashbackUiState.Idle,
                CashbackUiState.Loading -> {
                    Text(
                        text = "€0.00",
                        color = Color.White.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Loading your balance...",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                is CashbackUiState.Success -> {
                    Text(
                        text = formatEuro(cashbackUiState.account.balance),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Tap to view cashback details",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                is CashbackUiState.Error -> {
                    Text(
                        text = "Unavailable",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = cashbackUiState.message,
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    SecondaryButton(
                        text = "Retry",
                        onClick = onRetry
                    )
                }
            }
        }
    }
}

fun formatEuro(amount: BigDecimal): String {
    val formatter = DecimalFormat("0.00")
    return "€${formatter.format(amount)}"
}