package com.oaknroast.frontend.viewmodel.cashier

import OrderDTO
import java.time.LocalDate

sealed class CashierOrdersUiState {
    object Loading : CashierOrdersUiState()

    data class Success(
        val todayOrders: List<OrderDTO>,
        val previousOrders: List<OrderDTO> = emptyList(),
        val selectedOrder: OrderDTO? = null,
        val selectedPreviousDate: LocalDate? = null,
        val previousOrdersVisibleCount: Int = 10,
        val isLoadingPreviousOrders: Boolean = false
    ) : CashierOrdersUiState()

    data class Error(val message: String) : CashierOrdersUiState()
}