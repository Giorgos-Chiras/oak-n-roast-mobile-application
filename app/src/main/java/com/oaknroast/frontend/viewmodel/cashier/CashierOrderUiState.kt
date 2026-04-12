package com.oaknroast.frontend.viewmodel.cashier

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate

sealed class CashierOrdersUiState {
    object Loading : CashierOrdersUiState()

    data class Success @RequiresApi(Build.VERSION_CODES.O) constructor(
        val todayOrders: List<OrderDTO>,
        val previousOrders: List<OrderDTO> = emptyList(),
        val selectedOrder: OrderDTO? = null,
        val selectedPreviousDate: String? = LocalDate.now().toString(),
        val previousOrdersVisibleCount: Int = 10,
        val isLoadingPreviousOrders: Boolean = false,
        val isUpdatingStatus: Boolean = false,
        val statusUpdateError: String? = null
    ) : CashierOrdersUiState()

    data class Error(val message: String) : CashierOrdersUiState()
}