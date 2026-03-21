package com.oaknroast.frontend.ui.screens.checkout

import OrderDTO
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.repository.OrderRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ActiveOrderViewModel(
    private val orderRepository: OrderRepository = OrderRepository()
) : ViewModel() {

    private val _activeOrder = MutableStateFlow<OrderDTO?>(null)
    val activeOrder: StateFlow<OrderDTO?> = _activeOrder.asStateFlow()

    private var pollingJob: Job? = null

    private var cancelledAtMillis: Long? = null

    fun setActiveOrder(order: OrderDTO) {
        _activeOrder.value = order
        startPolling()
    }

    fun clearActiveOrder() {
        pollingJob?.cancel()
        pollingJob = null
        cancelledAtMillis = null
        _activeOrder.value = null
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

                delay(5000)
            }
        }
    }

}