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

    private val _uiState = MutableStateFlow(OrderHistoryUiState(isLoading = true))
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
                            _uiState.value = OrderHistoryUiState(
                                isLoading = false,
                                orders = orders.sortedByDescending { it.createdAt }
                            )
                        }
                        .onFailure {
                            _uiState.value = OrderHistoryUiState(
                                isLoading = false,
                                errorMessage = "Failed to load order history."
                            )
                        }
                }
                .onFailure {
                    _uiState.value = OrderHistoryUiState(
                        isLoading = false,
                        errorMessage = "Failed to load account information."
                    )
                }
        }
    }
}