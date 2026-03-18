package com.oaknroast.frontend.ui.screens.menu


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.CartItem
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.repository.CustomizationRepository
import com.oaknroast.frontend.repository.MenuItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.update
class MenuViewModel : ViewModel() {

    private val menuRepository = MenuItemRepository()
    private val customizationRepository = CustomizationRepository()

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val menuResult = menuRepository.getAllActiveMenuItems()
            val customizationResult = customizationRepository.getAllActiveCustomizations()

            val menuItems = menuResult.getOrElse { emptyList() }
            val customizations = customizationResult.getOrElse { emptyList() }

            val errorMessage = menuResult.exceptionOrNull()?.message
                ?: customizationResult.exceptionOrNull()?.message

            _uiState.update {
                it.copy(
                    isLoading = false,
                    items = menuItems,
                    customizations = customizations,
                    error = errorMessage
                )
            }
        }
    }


    fun loadMenuItems() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            menuRepository.getAllActiveMenuItems()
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
        val categories = uiState.value.items
            .map { it.category.trim() }
            .distinct()
            .sorted()

        return listOf("ALL") + categories
    }

    fun getFilteredItems(): List<MenuItemDTO> {
        val category = uiState.value.selectedCategory

        return if (category.equals("ALL", ignoreCase = true)) {
            uiState.value.items
        } else {
            uiState.value.items.filter {
                it.category.equals(category, ignoreCase = true)
            }
        }
    }

    fun getAllowedCustomizationsForMenuItem(menuItem: MenuItemDTO): List<CustomizationDTO> {
        val allowedTypes = menuItem.customization.map { it.trim().uppercase() }.toSet()

        return uiState.value.customizations.filter { customization ->
            customization.type.trim().uppercase() in allowedTypes
        }
    }

    fun addToCart(
        item: MenuItemDTO,
        selectedCustomizations: List<CustomizationDTO>,
        quantity: Int,
        note: String
    ) {
        val id = item.id ?: return
        val name = item.name ?: return

        val cartItem = CartItem(
            menuItemId = id,
            name = name,
            imagePath = item.imagePath,
            basePrice = item.basePrice,
            selectedCustomizations = selectedCustomizations,
            quantity = quantity,
            note = note
        )

        _cartItems.update { it + cartItem }
    }
}