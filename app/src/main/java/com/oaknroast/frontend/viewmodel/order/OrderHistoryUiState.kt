package com.oaknroast.frontend.viewmodel.order

import OrderDTO

data class OrderHistoryUiState(
    val isLoading: Boolean = false,
    val orders: List<OrderDTO> = emptyList(),
    val errorMessage: String? = null
)