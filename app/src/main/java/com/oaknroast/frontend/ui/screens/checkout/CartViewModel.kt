package com.oaknroast.frontend.ui.screens.checkout

import androidx.lifecycle.ViewModel
import com.oaknroast.frontend.model.CartItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CartViewModel : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addToCart(item: CartItem) {
        _cartItems.update { current ->
            current + item
        }
    }

    fun removeCartItem(item: CartItem) {
        _cartItems.update { current ->
            current.toMutableList().apply {
                remove(item)
            }
        }
    }

    fun removeCartItemAt(index: Int) {
        _cartItems.update { current ->
            current.toMutableList().apply {
                if (index in indices) removeAt(index)
            }
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun getSubtotal(): Double {
        return _cartItems.value.sumOf { item ->
            val customizationTotal = item.selectedCustomizations.sumOf { it.price }
            (item.basePrice + customizationTotal) * item.quantity
        }
    }
}