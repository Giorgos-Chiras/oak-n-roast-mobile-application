package com.oaknroast.frontend.ui.screens.menu


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.repository.MenuItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.update

class MenuViewModel : ViewModel() {

    private val repository = MenuItemRepository()

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    init {
        loadMenuItems()
    }

    fun loadMenuItems() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            repository.getAllActiveMenuItems()
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = items,
                            error = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "Failed to load menu items"
                        )
                    }
                }
        }
    }

    fun selectItem(item: MenuItemDTO) {
        _uiState.update { it.copy(selectedItem = item) }
    }

    fun clearSelectedItem() {
        _uiState.update { it.copy(selectedItem = null) }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun getAvailableCategories(): List<String> {
        return uiState.value.items
            .map { it.category.trim() }
            .distinct()
            .sorted()
    }

    fun getFilteredItems(): List<MenuItemDTO> {
        val category = uiState.value.selectedCategory
        return uiState.value.items.filter { it.category.equals(category, ignoreCase = true) }
    }

    fun addToCart(
        item: MenuItemDTO,
        selectedCustomizations: List<String>,
        quantity: Int
    ) {
        val id = item.id ?: return
        val name = item.name ?: return

        val cartItem = CartItem(
            menuItemId = id,
            name = name,
            imagePath = item.imagePath,
            basePrice = item.basePrice,
            selectedCustomizations = selectedCustomizations,
            quantity = quantity
        )

        _cartItems.update { it + cartItem }
    }

    fun getCartItemCount(): Int {
        return cartItems.value.sumOf { it.quantity }
    }
}