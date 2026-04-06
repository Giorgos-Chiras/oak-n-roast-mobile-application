package com.oaknroast.frontend.viewmodel.menuItems

import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO

data class MenuItemsManagementUiState(
    val isLoading: Boolean = false,
    val items: List<MenuItemDTO> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSaving: Boolean = false
)