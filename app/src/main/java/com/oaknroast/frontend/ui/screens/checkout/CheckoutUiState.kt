package com.oaknroast.frontend.ui.screens.checkout

import OrderDTO

data class CheckoutUiState(
    val isPlacingOrder: Boolean = false,
    val selectedPickupTime: String? = "ASAP",
    val error: String? = null,
    val showConfirmationDialog: Boolean = false,
    val showPlaceOrderConfirmationDialog: Boolean = false,
    val confirmedPickupTime: String? = null,
    val placedOrder: OrderDTO? = null
)