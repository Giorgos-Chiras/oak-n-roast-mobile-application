package com.oaknroast.frontend.ui.screens.checkout

import OakHeader
import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.checkout.CheckoutCartItemCard
import com.oaknroast.frontend.ui.components.checkout.CheckoutSummaryCard
import com.oaknroast.frontend.ui.components.checkout.PickupTimeSelector
import com.oaknroast.frontend.ui.components.error.InlineErrorBanner
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.*
import com.oaknroast.frontend.utils.formatPickupTime


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CheckoutScreen(
    checkoutViewModel: CheckoutViewModel,
    cartViewModel: CartViewModel,
    hasActiveOrder: Boolean,
    isStoreClosed: Boolean,
    onBackClick: () -> Unit,
    onOrderPlaced: (OrderDTO) -> Unit
) {
    val cartItems by cartViewModel.cartItems.collectAsState()
    val uiState by checkoutViewModel.uiState.collectAsState()

    val pickupOptions = remember {
        listOf("ASAP", "In 15 min", "In 30 min", "In 45 min", "In 1 hour")
    }

    val subtotal = cartItems.sumOf { item ->
        val customizationTotal = item.selectedCustomizations.sumOf { it.price }
        (item.basePrice + customizationTotal) * item.quantity
    }

    val itemCount = cartItems.sumOf { it.quantity }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            OakHeader(onBackClick = onBackClick)

            AnimatedVisibility(
                visible = uiState.error != null,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                InlineErrorBanner(
                    message = uiState.error ?: "Something went wrong",
                    onDismiss = { checkoutViewModel.clearError() },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))

                    PickupTimeSelector(
                        options = pickupOptions,
                        selectedTime = uiState.selectedPickupTime,
                        onTimeSelected = checkoutViewModel::selectPickupTime
                    )
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        shadowElevation = 2.dp
                    ) {
                        BodyText(
                            text = "* Orders are pickup only at your selected time and must be paid in store.",
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TitleText(text = "Your Order")

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = OakOrange.copy(alpha = 0.12f)
                        ) {
                            SubtitleText(
                                text = "$itemCount item${if (itemCount != 1) "s" else ""}",
                                color = OakOrange,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                itemsIndexed(cartItems) { index, item ->
                    val alpha by animateFloatAsState(
                        targetValue = 1f,
                        animationSpec = tween(250, delayMillis = index * 50),
                        label = "itemAlpha"
                    )

                    Box(modifier = Modifier.alpha(alpha)) {
                        CheckoutCartItemCard(
                            item = item,
                            onRemoveClick = { cartViewModel.removeCartItem(item) },
                            onQuantityChange = { newQty ->
                                cartViewModel.updateQuantity(item, newQty)
                            }
                        )
                    }
                }

                item {
                    CheckoutSummaryCard(cartItems = cartItems)
                }
            }

            Surface(
                color = Background,
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TitleText(text = "Total")
                        TitleText(
                            text = "€${"%.2f".format(subtotal)}",
                            color = OakOrange
                        )
                    }

                    if (hasActiveOrder) {
                        InlineErrorBanner(
                            message = "You already have an active order. Please wait for it to complete or cancel it before placing a new one.",
                            onDismiss = {}
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (isStoreClosed) {
                        InlineErrorBanner(
                            message = "The store is currently closed. Ordering is unavailable.",
                            onDismiss = {}
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    PrimaryButton(
                        text = "Place Order",
                        onClick = {
                            checkoutViewModel.showPlaceOrderConfirmation()
                        },
                        enabled = cartItems.isNotEmpty() &&
                                !uiState.isPlacingOrder &&
                                !hasActiveOrder &&
                                !isStoreClosed,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (uiState.showPlaceOrderConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { checkoutViewModel.hidePlaceOrderConfirmation() },
                containerColor = SurfaceWhite,
                shape = RoundedCornerShape(28.dp),
                title = {
                    TitleText(text = "Confirm Order")
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SubtitleText(
                            text = "Are you sure you want to place this order?",
                            color = TextPrimary
                        )

                        BodyText(
                            text = "* Orders are pickup only and paid in store.",
                            color = TextSecondary
                        )
                    }
                },
                confirmButton = {
                    PrimaryButton(
                        text = if (uiState.isPlacingOrder) "Placing..." else "Confirm",
                        onClick = {
                            checkoutViewModel.hidePlaceOrderConfirmation()
                            checkoutViewModel.placeOrder(
                                cartItems = cartItems,
                                hasActiveOrder = hasActiveOrder,
                                isStoreClosed = isStoreClosed,
                            )
                        },
                        enabled = !uiState.isPlacingOrder,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                dismissButton = {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = { checkoutViewModel.hidePlaceOrderConfirmation() }
                    )
                }
            )
        }

        if (uiState.showConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { },
                containerColor = SurfaceWhite,
                shape = RoundedCornerShape(28.dp),
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TitleText(text = "Order Confirmed!")
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SubtitleText(
                            text = "Your order has been placed successfully.",
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Background,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TitleText(
                                    text = formatPickupTime(uiState.confirmedPickupTime),
                                    color = OakOrange
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    PrimaryButton(
                        text = "Done",
                        onClick = {
                            val placedOrder = uiState.placedOrder ?: return@PrimaryButton
                            cartViewModel.clearCart()
                            checkoutViewModel.dismissConfirmation()
                            onOrderPlaced(placedOrder)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )
        }
    }
}


