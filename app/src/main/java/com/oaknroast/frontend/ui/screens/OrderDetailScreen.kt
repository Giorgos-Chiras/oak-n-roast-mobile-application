package com.oaknroast.frontend.ui.screens

import OakHeader
import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.ui.components.orders.OrderDetailsItemCard
import com.oaknroast.frontend.ui.components.orders.OrderStatusCard
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.utils.formatPickupTime

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OrderDetailsScreen(
    order: OrderDTO,
    onBackClick: () -> Unit
) {
    val formattedPickupTime = formatPickupTime(order.pickupTime)

    HandleBackPress(
        onBack = onBackClick
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(16.dp)
    ) {
        OakHeader(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(16.dp))

        TitleText(
            text = "Order Details",
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        OrderStatusCard(
            order = order,
            formattedPickupTime = formattedPickupTime
        )

        Spacer(modifier = Modifier.height(16.dp))

        TitleText(
            text = "Items",
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(order.items) { item ->
                OrderDetailsItemCard(item = item)
            }
        }
    }
}