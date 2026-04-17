package com.oaknroast.frontend.ui.screens.checkout

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.model.OrderDTOs.OrderCreateDTO
import com.oaknroast.frontend.model.OrderDTOs.OrderItemCreateDTO
import com.oaknroast.frontend.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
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

    fun placeOrder(
        cartItems: List<CartItem>,
        hasActiveOrder: Boolean,
        isStoreClosed: Boolean
    ) {
        if (_uiState.value.isPlacingOrder) return

        if (cartItems.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                error = "Your cart is empty."
            )
            return
        }

        if (hasActiveOrder) {
            _uiState.value = _uiState.value.copy(
                error = "You already have an active order."
            )
            return
        }

        if (isStoreClosed) {
            _uiState.value = _uiState.value.copy(
                error = "The store is currently closed."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isPlacingOrder = true,
                error = null
            )

            val pickupTime = resolvePickupTime(_uiState.value.selectedPickupTime)

            val orderCreateDTO = OrderCreateDTO(
                pickupTime = pickupTime,
                items = cartItems.map { item ->
                    OrderItemCreateDTO(
                        menuItemId = item.menuItemId,
                        quantity = item.quantity,
                        customizations = item.selectedCustomizations.map { it.id!! },
                        note = item.note
                    )
                }
            )

            orderRepository.createOrder(orderCreateDTO)
                .onSuccess { order ->
                    _uiState.value = _uiState.value.copy(
                        isPlacingOrder = false,
                        error = null,
                        showConfirmationDialog = true,
                        confirmedPickupTime = order.pickupTime ?: pickupTime,
                        placedOrder = order,
                        showPlaceOrderConfirmationDialog = false
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isPlacingOrder = false,
                        error = throwable.message ?: "Failed to place order.",
                        showPlaceOrderConfirmationDialog = false
                    )
                }
        }
    }

    private fun resolvePickupTime(selection: String?): String {
        val zoneId = ZoneId.of("Asia/Nicosia")
        val now = LocalDateTime.now(zoneId)

        val pickupDateTime = when (selection) {
            "In 15 min" -> now.plusMinutes(15)
            "In 30 min" -> now.plusMinutes(30)
            "In 45 min" -> now.plusMinutes(45)
            "In 1 hour" -> now.plusHours(1)
            "ASAP", null -> now.plusMinutes(10)
            else -> now
        }

        return pickupDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }
}