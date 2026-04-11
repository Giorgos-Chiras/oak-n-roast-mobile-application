package com.oaknroast.frontend.viewmodel.order

import OrderDTO

data class OrderHistoryUiState(
    val orders: List<OrderDTO> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedFromDate: String = "",
    val selectedToDate: String = ""
)