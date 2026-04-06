package com.oaknroast.frontend.viewmodel.menuItems


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemUpdateDTO
import com.oaknroast.frontend.repository.MenuItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch



class MenuItemsManagementViewModel(
    private val repository: MenuItemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuItemsManagementUiState())
    val uiState: StateFlow<MenuItemsManagementUiState> = _uiState.asStateFlow()

    init {
        loadMenuItems()
    }

    fun loadMenuItems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            repository.getAllMenuItems()
                .onSuccess { items ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        items = items,
                        errorMessage = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load menu items"
                    )
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    fun createMenuItem(
        name: String,
        description: String,
        basePrice: String,
        category: String,
        type: String,
        customizations: List<String>
    ) {
        val price = basePrice.toDoubleOrNull()
        if (name.isBlank() || price == null || category.isBlank() || type.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please fill all required fields correctly"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            val dto = MenuItemCreateDTO(
                name = name.trim(),
                description = description.trim().ifBlank { null },
                basePrice = price,
                category = category.trim(),
                type = type.trim(),
                customization = customizations,
                imagePath = null
            )

            repository.createMenuItem(dto)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Menu item created successfully"
                    )
                    loadMenuItems()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to create menu item"
                    )
                }
        }
    }

    fun updateMenuItem(
        original: MenuItemDTO,
        name: String,
        description: String,
        basePrice: String,
        category: String
    ) {
        val parsedPrice = basePrice.toDoubleOrNull()

        val dto = MenuItemUpdateDTO(
            name = name.trim().takeIf { it.isNotBlank() && it != original.name },
            description = description.takeIf { it != (original.description ?: "") }?.trim(),
            basePrice = parsedPrice?.takeIf { it != original.basePrice },
            category = category.trim().takeIf { it.isNotBlank() && it != original.category },
            imagePath = null
        )

        if (
            dto.name == null &&
            dto.description == null &&
            dto.basePrice == null &&
            dto.category == null &&
            dto.imagePath == null
        ) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "No changes detected"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updateMenuItem(original.id, dto)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Menu item updated successfully"
                    )
                    loadMenuItems()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to update menu item"
                    )
                }
        }
    }

    fun deleteMenuItem(itemId: Long?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.deleteMenuItem(itemId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Menu item deleted successfully"
                    )
                    loadMenuItems()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to delete menu item"
                    )
                }
        }
    }

    fun toggleActiveStatus(itemId: Long?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.toggleActiveStatus(itemId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Menu item status updated"
                    )
                    loadMenuItems()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to update menu item status"
                    )
                }
        }
    }
}