package com.oaknroast.frontend.ui.screens.checkout

import OrderDTO
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.model.OrderDTOs.OrderCreateDTO
import com.oaknroast.frontend.model.toOrderItemCreateDTO
import com.oaknroast.frontend.repository.OrderRepository
import com.oaknroast.frontend.utils.mapPickupOptionToDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class CheckoutViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun selectPickupTime(time: String) {
        _uiState.value = _uiState.value.copy(selectedPickupTime = time)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun showPlaceOrderConfirmation() {
        _uiState.value = _uiState.value.copy(
            showPlaceOrderConfirmationDialog = true
        )
    }

    fun hidePlaceOrderConfirmation() {
        _uiState.value = _uiState.value.copy(
            showPlaceOrderConfirmationDialog = false
        )
    }

    fun dismissConfirmation() {
        _uiState.value = _uiState.value.copy(
            showConfirmationDialog = false,
            confirmedPickupTime = null,
            placedOrder = null
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun placeOrder(
        cartItems: List<CartItem>,
        hasActiveOrder: Boolean,
        onSuccess: (OrderDTO) -> Unit
    ) {
        if (hasActiveOrder) {
            _uiState.update {
                it.copy(
                    error = "You already have an active order. Cancel it before placing a new one.",
                    showPlaceOrderConfirmationDialog = false
                )
            }
            return
        }

        val pickupTime = _uiState.value.selectedPickupTime

        Log.d("Pickup Time", pickupTime.toString())
        Log.d("Current Pickup Time", LocalDateTime.now().toString())

        if (cartItems.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                error = "Your cart is empty.",
                showPlaceOrderConfirmationDialog = false
            )
            return
        }

        if (pickupTime.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(
                error = "Please select a pickup time.",
                showPlaceOrderConfirmationDialog = false
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isPlacingOrder = true,
                error = null,
                showPlaceOrderConfirmationDialog = false
            )

            val actualPickupTime = mapPickupOptionToDateTime(pickupTime)

            val orderDto = OrderCreateDTO(
                items = cartItems.map { it.toOrderItemCreateDTO() },
                pickupTime = actualPickupTime
            )

            orderRepository.createOrder(orderDto)
                .onSuccess { order ->
                    _uiState.value = _uiState.value.copy(
                        isPlacingOrder = false,
                        showConfirmationDialog = true,
                        confirmedPickupTime = actualPickupTime,
                        placedOrder = order
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isPlacingOrder = false,
                        error = throwable.message ?: "Failed to place order."
                    )
                }
        }
    }
}