package com.oaknroast.frontend.ui.screens.checkout

import OrderDTO
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.remote.SessionManager
import com.oaknroast.frontend.repository.OrderRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ActiveOrderViewModel(
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _activeOrder = MutableStateFlow<OrderDTO?>(null)
    val activeOrder: StateFlow<OrderDTO?> = _activeOrder.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isCancelling = MutableStateFlow(false)
    val isCancelling: StateFlow<Boolean> = _isCancelling.asStateFlow()

    private val _cancelError = MutableStateFlow<String?>(null)
    val cancelError: StateFlow<String?> = _cancelError.asStateFlow()

    private var pollingJob: Job? = null
    private var cancelledAtMillis: Long? = null

    fun loadActiveOrder() {
        val userId = sessionManager.getUserId() ?: return

        viewModelScope.launch {
            _isLoading.value = true

            orderRepository.getOrdersByUserId(userId)
                .onSuccess { orders ->
                    val active = orders.firstOrNull { order ->
                        order.orderStatus?.uppercase() !in setOf("COMPLETED", "CANCELLED")
                    }

                    _activeOrder.value = active

                    if (active != null) {
                        startPolling()
                    } else {
                        pollingJob?.cancel()
                        pollingJob = null
                        cancelledAtMillis = null
                    }
                }
                .onFailure {
                    _activeOrder.value = null
                    pollingJob?.cancel()
                    pollingJob = null
                    cancelledAtMillis = null
                }

            _isLoading.value = false
        }
    }

    fun setActiveOrder(order: OrderDTO) {
        _activeOrder.value = order
        cancelledAtMillis = null
        startPolling()
    }

    fun clearActiveOrder() {
        pollingJob?.cancel()
        pollingJob = null
        cancelledAtMillis = null
        _activeOrder.value = null
    }

    fun clearCancelError() {
        _cancelError.value = null
    }

    fun cancelActiveOrder() {
        val orderId = _activeOrder.value?.id ?: return

        viewModelScope.launch {
            _isCancelling.value = true
            _cancelError.value = null

            orderRepository.updateOrderStatus(orderId, "CANCELLED")
                .onSuccess { updatedOrder ->
                    _activeOrder.value = updatedOrder
                    if (updatedOrder.orderStatus?.uppercase() == "CANCELLED") {
                        cancelledAtMillis = System.currentTimeMillis()
                    }
                }
                .onFailure { throwable ->
                    _cancelError.value = throwable.message ?: "Failed to cancel order."
                }

            _isCancelling.value = false
        }
    }

    private fun startPolling() {
        val orderId = _activeOrder.value?.id ?: return

        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                orderRepository.getOrderById(orderId)
                    .onSuccess { updatedOrder ->
                        val status = updatedOrder.orderStatus?.uppercase()
                        _activeOrder.value = updatedOrder

                        when (status) {
                            "COMPLETED" -> {
                                clearActiveOrder()
                                return@launch
                            }

                            "CANCELLED" -> {
                                val now = System.currentTimeMillis()

                                if (cancelledAtMillis == null) {
                                    cancelledAtMillis = now
                                }

                                val elapsed = now - (cancelledAtMillis ?: now)

                                if (elapsed >= 5 * 60 * 1000L) {
                                    clearActiveOrder()
                                    return@launch
                                }
                            }

                            else -> {
                                cancelledAtMillis = null
                            }
                        }
                    }
                    .onFailure {
                    }

                delay(5000)
            }
        }
    }
}