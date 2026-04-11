package com.oaknroast.frontend.viewmodel.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.repository.AuthRepository
import com.oaknroast.frontend.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class OrderHistoryViewModel(
    private val orderRepository: OrderRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderHistoryUiState())
    val uiState: StateFlow<OrderHistoryUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            authRepository.getCurrentUser()
                .onSuccess { user ->
                    orderRepository.getOrdersByUserId(user.id)
                        .onSuccess { orders ->
                            val filteredOrders = orders
                                .filter {
                                    it.orderStatus?.uppercase() in setOf("COMPLETED", "CANCELLED")
                                }

                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                orders = filteredOrders,
                                errorMessage = null
                            )
                        }
                        .onFailure { error ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = error.message ?: "Failed to load orders."
                            )
                        }
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load user."
                    )
                }
        }
    }

    fun setFromDate(date: String) {
        _uiState.value = _uiState.value.copy(
            selectedFromDate = date
        )
    }

    fun setToDate(date: String) {
        _uiState.value = _uiState.value.copy(
            selectedToDate = date
        )
    }

    fun clearFromDate() {
        _uiState.value = _uiState.value.copy(
            selectedFromDate = ""
        )
    }

    fun clearToDate() {
        _uiState.value = _uiState.value.copy(
            selectedToDate = ""
        )
    }
}