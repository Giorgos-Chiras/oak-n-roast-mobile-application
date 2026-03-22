package com.oaknroast.frontend.ui.screens

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.ui.OrdersFlowScreen
import com.oaknroast.frontend.ui.components.OngoingOrderBanner
import com.oaknroast.frontend.ui.navigation.MainTab
import com.oaknroast.frontend.ui.screens.checkout.ActiveOrderViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    activeOrder: OrderDTO? = null,
    onViewOrderClick: () -> Unit = {},
    onCancelOrderClick: () -> Unit = {},
    isCancelling: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        activeOrder?.let { order ->
            if (order.orderStatus?.uppercase() != "COMPLETED") {
                OngoingOrderBanner(
                    order = order,
                    onViewOrderClick = onViewOrderClick,
                    onCancelOrderClick = onCancelOrderClick,
                    isCancelling = isCancelling
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}