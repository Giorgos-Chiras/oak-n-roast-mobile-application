package com.oaknroast.frontend.viewmodel.cashier

import OrderDTO
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.utils.createdAtMillis
import com.oaknroast.frontend.utils.isOnDate
import com.oaknroast.frontend.utils.isTodayOrder
import com.oaknroast.frontend.utils.sortForCashier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
class CashierOrdersViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CashierOrdersUiState>(CashierOrdersUiState.Loading)
    val uiState: StateFlow<CashierOrdersUiState> = _uiState

    private var pollingJob: Job? = null
    private var allOrdersCache: List<OrderDTO> = emptyList()
    private var previousOrdersPhoneQuery: String = ""

    init {
        loadOrders()
        startPolling()
    }

    fun loadOrders() {
        viewModelScope.launch {
            val current = _uiState.value as? CashierOrdersUiState.Success

            if (current == null) {
                _uiState.value = CashierOrdersUiState.Loading
            }

            orderRepository.getAllOrders()
                .onSuccess { orders ->
                    allOrdersCache = orders

                    val todayOrders = orders
                        .filter { it.isTodayOrder() }
                        .sortForCashier()

                    val selectedDate = current?.selectedPreviousDate
                    val selectedId = current?.selectedOrder?.id

                    val previousOrders = when {
                        previousOrdersPhoneQuery.isNotBlank() -> {
                            filterPreviousOrdersByPhone(previousOrdersPhoneQuery)
                        }

                        selectedDate != null -> {
                            orders
                                .filter { !it.isTodayOrder() && it.isOnDate(selectedDate) }
                                .sortedByDescending { it.createdAtMillis() }
                        }

                        else -> emptyList()
                    }

                    val selectedOrder = orders.find { it.id == selectedId }

                    _uiState.value = CashierOrdersUiState.Success(
                        todayOrders = todayOrders,
                        previousOrders = previousOrders,
                        selectedOrder = selectedOrder,
                        selectedPreviousDate = selectedDate,
                        previousOrdersVisibleCount = current?.previousOrdersVisibleCount ?: 10,
                        isLoadingPreviousOrders = false
                    )
                }
                .onFailure { error ->
                    _uiState.value = CashierOrdersUiState.Error(
                        error.message ?: "Failed to load orders"
                    )
                }
        }
    }

    fun selectOrder(order: OrderDTO) {
        val current = _uiState.value as? CashierOrdersUiState.Success ?: return
        _uiState.value = current.copy(selectedOrder = order)
    }

    fun closeSelectedOrder() {
        val current = _uiState.value as? CashierOrdersUiState.Success ?: return
        _uiState.value = current.copy(selectedOrder = null)
    }

    fun setPreviousOrdersDate(date: LocalDate) {
        previousOrdersPhoneQuery = ""

        val current = _uiState.value as? CashierOrdersUiState.Success ?: return

        val previousOrders = allOrdersCache
            .filter { !it.isTodayOrder() && it.isOnDate(date) }
            .sortedByDescending { it.createdAtMillis() }

        _uiState.value = current.copy(
            selectedPreviousDate = date,
            previousOrders = previousOrders,
            previousOrdersVisibleCount = 10,
            isLoadingPreviousOrders = false
        )
    }

    fun clearPreviousOrdersDate() {
        val current = _uiState.value as? CashierOrdersUiState.Success ?: return

        _uiState.value = current.copy(
            selectedPreviousDate = null,
            previousOrders = if (previousOrdersPhoneQuery.isNotBlank()) {
                filterPreviousOrdersByPhone(previousOrdersPhoneQuery)
            } else {
                emptyList()
            },
            previousOrdersVisibleCount = 10,
            isLoadingPreviousOrders = false
        )
    }

    fun setPreviousOrdersPhoneQuery(query: String) {
        previousOrdersPhoneQuery = query.filter(Char::isDigit)
    }

    fun searchPreviousOrdersByPhone() {
        val current = _uiState.value as? CashierOrdersUiState.Success ?: return

        val previousOrders = if (previousOrdersPhoneQuery.isBlank()) {
            emptyList()
        } else {
            filterPreviousOrdersByPhone(previousOrdersPhoneQuery)
        }

        _uiState.value = current.copy(
            selectedPreviousDate = null,
            previousOrders = previousOrders,
            previousOrdersVisibleCount = 10,
            isLoadingPreviousOrders = false
        )
    }

    fun clearPreviousOrdersPhoneSearch() {
        previousOrdersPhoneQuery = ""
        val current = _uiState.value as? CashierOrdersUiState.Success ?: return

        _uiState.value = current.copy(
            previousOrders = if (current.selectedPreviousDate != null) {
                allOrdersCache
                    .filter { !it.isTodayOrder() && it.isOnDate(current.selectedPreviousDate) }
                    .sortedByDescending { it.createdAtMillis() }
            } else {
                emptyList()
            },
            previousOrdersVisibleCount = 10,
            isLoadingPreviousOrders = false
        )
    }

    fun loadMorePreviousOrders() {
        val current = _uiState.value as? CashierOrdersUiState.Success ?: return
        _uiState.value = current.copy(
            previousOrdersVisibleCount = current.previousOrdersVisibleCount + 10
        )
    }

    fun acceptOrder(orderId: Long) = updateStatus(orderId, "PREPARING")
    fun markReady(orderId: Long) = updateStatus(orderId, "READY")
    fun markCompleted(orderId: Long) = updateStatus(orderId, "COMPLETED")
    fun cancelOrder(orderId: Long) = updateStatus(orderId, "CANCELLED")

    private fun updateStatus(orderId: Long, status: String) {
        viewModelScope.launch {
            orderRepository.updateOrderStatus(orderId, status)
                .onSuccess { loadOrders() }
                .onFailure { error ->
                    _uiState.value = CashierOrdersUiState.Error(
                        error.message ?: "Failed to update order status"
                    )
                }
        }
    }

    private fun filterPreviousOrdersByPhone(query: String): List<OrderDTO> {
        return allOrdersCache
            .filter { !it.isTodayOrder() }
            .filter { order ->
                val digitsOnlyPhone = order.phoneNumber
                    ?.filter(Char::isDigit)
                    .orEmpty()

                digitsOnlyPhone.contains(query)
            }
            .sortedByDescending { it.createdAtMillis() }
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(5000)
                loadOrders()
            }
        }
    }

    override fun onCleared() {
        pollingJob?.cancel()
        super.onCleared()
    }
}
