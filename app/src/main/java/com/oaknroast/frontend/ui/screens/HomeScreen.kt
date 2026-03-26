package com.oaknroast.frontend.ui.screens

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.OngoingOrderBanner
import com.oaknroast.frontend.ui.components.cashback.CashbackCard
import com.oaknroast.frontend.ui.screens.cashbackScreens.CashbackUiState


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    activeOrder: OrderDTO? = null,
    cashbackUiState: CashbackUiState = CashbackUiState.Idle,
    onCashbackClick: () -> Unit = {},
    onRetryCashback: () -> Unit = {},
    onViewOrderClick: () -> Unit = {},
    onCancelOrderClick: () -> Unit = {},
    isCancelling: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        CashbackCard(
            cashbackUiState = cashbackUiState,
            onClick = onCashbackClick,
            onRetry = onRetryCashback
        )

        Spacer(modifier = Modifier.height(16.dp))

        activeOrder?.let { order ->
            if (order.orderStatus?.uppercase() != "COMPLETED") {
                OngoingOrderBanner(
                    order = order,
                    onViewOrderClick = onViewOrderClick,
                    onCancelOrderClick = onCancelOrderClick,
                    isCancelling = isCancelling
                )
            }
        }
    }
}