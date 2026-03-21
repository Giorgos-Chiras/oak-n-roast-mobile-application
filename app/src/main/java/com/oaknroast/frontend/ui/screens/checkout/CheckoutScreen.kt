package com.oaknroast.frontend.ui.screens.checkout

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import com.oaknroast.frontend.ui.components.checkout.CheckoutCartItemCard
import com.oaknroast.frontend.ui.components.checkout.PickupTimeSelector
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oaknroast.frontend.ui.components.checkout.CheckoutSummaryCard
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.utils.formatPickupTime

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CheckoutScreen(
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel = viewModel(),
    onBackClick: () -> Unit,
    onOrderPlaced: (OrderDTO) -> Unit
) {
    val cartItems by cartViewModel.cartItems.collectAsState()
    val uiState by checkoutViewModel.uiState.collectAsState()

    val pickupOptions = remember {
        listOf(
            "ASAP",
            "In 15 min",
            "In 30 min",
            "In 45 min",
            "In 1 hour"
        )
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TitleText(
                text = "Checkout",
                modifier = Modifier.weight(1f)
            )

            Surface(
                onClick = onBackClick,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                ),
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    SubtitleText(
                        text = "Back",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.error != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SubtitleText(
                        text = uiState.error ?: "Something went wrong",
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    TextButton(onClick = { checkoutViewModel.clearError() }) {
                        SubtitleText(
                            text = "Dismiss",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                PickupTimeSelector(
                    options = pickupOptions,
                    selectedTime = uiState.selectedPickupTime,
                    onTimeSelected = checkoutViewModel::selectPickupTime
                )
            }

            item {
                TitleText(text = "Your Items")
            }

            items(cartItems) { item ->
                CheckoutCartItemCard(
                    item = item,
                    onRemoveClick = { cartViewModel.removeCartItem(item) }
                )
            }

            item {
                CheckoutSummaryCard(cartItems = cartItems)
            }
        }

        Button(
            onClick = {
                checkoutViewModel.placeOrder(
                    cartItems = cartItems,
                    onSuccess = { order ->
                        onOrderPlaced(order)
                    }
                )
            },
            enabled = cartItems.isNotEmpty() && !uiState.isPlacingOrder,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            if (uiState.isPlacingOrder) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                SubtitleText(
                    text = "Place Order",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
    if (uiState.showConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                Button(
                    onClick = {
                        val placedOrder = uiState.placedOrder ?: return@Button
                        cartViewModel.clearCart()
                        checkoutViewModel.dismissConfirmation()
                        onOrderPlaced(placedOrder)
                    }
                ) {
                    SubtitleText(
                        text = "Done",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            title = {
                TitleText(text = "Order Confirmed")
            },
            text = {
                Column {
                    SubtitleText(
                        text = "Your order has been placed successfully.",
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SubtitleText(
                        text = "Pickup time:",
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    BodyText(
                        text = formatPickupTime( uiState.confirmedPickupTime) ?: "-",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
    }
}