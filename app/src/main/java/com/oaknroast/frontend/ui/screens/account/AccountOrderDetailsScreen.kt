package com.oaknroast.frontend.ui.screens.account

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.ui.components.orders.OrderDetailsItemCard
import com.oaknroast.frontend.ui.components.orders.OrderStatusChip
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary
import com.oaknroast.frontend.utils.formatDateTime

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AccountOrderDetailsScreen(
    order: OrderDTO,
    onBackClick: () -> Unit
) {
    val formattedCreatedAt = formatDateTime(order.createdAt.toString())

    HandleBackPress(
        onBack = onBackClick
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OakHeader(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            TitleText(text = "Order Details")
            Spacer(modifier = Modifier.height(6.dp))

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.18f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            BodyText(text = "Order")

                            Spacer(modifier = Modifier.height(4.dp))

                            SubtitleText(
                                text = formattedCreatedAt,
                                color = TextPrimary
                            )
                        }

                        order.orderStatus?.let { status ->
                            OrderStatusChip(status = status)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AccountOrderDetailRow(
                        label = "Total",
                        value = "€${"%.2f".format(order.finalAmount ?: 0.0)}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            TitleText(text = "Items")

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(order.items) { item ->
                    OrderDetailsItemCard(item = item)
                }
            }
        }
    }
}

@Composable
fun AccountOrderDetailRow(
    label: String,
    value: String
) {
    Column {
        BodyText(text = label)
        Spacer(modifier = Modifier.height(4.dp))
        SubtitleText(
            text = value,
            color = TextPrimary
        )
    }
}