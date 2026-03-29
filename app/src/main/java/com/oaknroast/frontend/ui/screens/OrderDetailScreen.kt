package com.oaknroast.frontend.ui.screens

import OakHeader
import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.orders.OrderDetailsItemCard
import com.oaknroast.frontend.ui.components.orders.OrderStatusCard
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.utils.formatPickupTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun OrderDetailsScreen(
    order: OrderDTO,
    onBackClick: () -> Unit
) {
    val formattedPickupTime = formatPickupTime(order.pickupTime)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(16.dp)
    ) {
        OakHeader()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TitleText(
                text = "Order Details",
                modifier = Modifier.weight(1f),
                color = TextPrimary
            )

            Surface(
                onClick = onBackClick,
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(
                    1.2.dp,
                    OakOrange.copy(alpha = 0.3f)
                ),
                tonalElevation = 0.dp,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = OakOrange,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    SubtitleText(
                        text = "Back",
                        color = OakOrange
                    )
                }
            }
        }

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