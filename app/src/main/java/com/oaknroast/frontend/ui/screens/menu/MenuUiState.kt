package com.oaknroast.frontend.ui.screens.menu

import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO

data class MenuUiState(
    val isLoading: Boolean = false,
    val items: List<MenuItemDTO> = emptyList(),
    val error: String? = null,
    val selectedItem: MenuItemDTO? = null,
    val selectedCategory: String = "COLD_COFFEES"
)