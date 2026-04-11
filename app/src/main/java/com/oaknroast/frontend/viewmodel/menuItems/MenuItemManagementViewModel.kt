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
import java.io.File

class MenuItemsManagementViewModel(
    private val repository: MenuItemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuItemsManagementUiState())
    val uiState: StateFlow<MenuItemsManagementUiState> = _uiState.asStateFlow()

    init {
        loadMenuItems()
    }

    private fun mapErrorMessage(error: Throwable?, fallback: String): String {
        val rawMessage = error?.message.orEmpty()

        return when {
            rawMessage.contains("413") ||
                    rawMessage.contains("Request Failed 413", ignoreCase = true) ->
                "The selected file is too big. Maximum file size is 5 MB."

            else -> error?.message ?: fallback
        }
    }

    fun loadMenuItems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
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
                        errorMessage = mapErrorMessage(error, "Failed to load menu items")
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
        customizations: List<String>,
        imageFile: File?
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

            repository.createMenuItem(dto, imageFile)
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
                        errorMessage = mapErrorMessage(error, "Failed to create menu item")
                    )
                }
        }
    }

    fun updateMenuItem(
        original: MenuItemDTO,
        name: String,
        description: String,
        basePrice: String,
        category: String,
        selectedCustomizations: List<String>,
        imageFile: File?
    ) {
        val parsedPrice = basePrice.toDoubleOrNull()

        val dto = MenuItemUpdateDTO(
            name = name.trim().ifBlank { original.name },
            description = description.trim().ifBlank { original.description ?: "" },
            basePrice = parsedPrice ?: original.basePrice,
            category = category.trim().ifBlank { original.category },
            imagePath = original.imagePath
        )

        val originalCustomizations = original.customization.toSet()
        val newCustomizations = selectedCustomizations.toSet()

        val customizationsToAdd = newCustomizations - originalCustomizations
        val customizationsToRemove = originalCustomizations - newCustomizations

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updateMenuItem(original.id!!, dto, imageFile)
                .onSuccess {
                    var failedMessage: String? = null

                    for (customization in customizationsToAdd) {
                        repository.addCustomization(original.id!!, customization)
                            .onFailure { error ->
                                failedMessage = mapErrorMessage(error, "Failed to add customization")
                            }
                        if (failedMessage != null) break
                    }

                    if (failedMessage == null) {
                        for (customization in customizationsToRemove) {
                            repository.removeCustomization(original.id!!, customization)
                                .onFailure { error ->
                                    failedMessage = mapErrorMessage(error, "Failed to remove customization")
                                }
                            if (failedMessage != null) break
                        }
                    }

                    if (failedMessage != null) {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = failedMessage
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            successMessage = "Menu item updated successfully"
                        )
                        loadMenuItems()
                    }
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = mapErrorMessage(error, "Failed to update menu item")
                    )
                }
        }
    }

    fun deleteMenuItem(itemId: Long?) {
        if (itemId == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Invalid menu item ID"
            )
            return
        }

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
                        successMessage = "Menu item removal processed"
                    )
                    loadMenuItems()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = mapErrorMessage(error, "Failed to remove menu item")
                    )
                }
        }
    }

    fun toggleActiveStatus(id: Long?) {
        if (id == null) return

        val currentItems = _uiState.value.items
        val targetItem = currentItems.find { it.id == id } ?: return
        val newStatus = !targetItem.activeStatus

        val optimisticallyUpdatedItems = currentItems.map { item ->
            if (item.id == id) {
                item.copy(activeStatus = newStatus)
            } else {
                item
            }
        }

        _uiState.value = _uiState.value.copy(
            items = optimisticallyUpdatedItems,
            errorMessage = null
        )

        viewModelScope.launch {
            repository.toggleActiveStatus(id)
                .onFailure { error ->
                    val revertedItems = _uiState.value.items.map { item ->
                        if (item.id == id) {
                            item.copy(activeStatus = targetItem.activeStatus)
                        } else {
                            item
                        }
                    }

                    _uiState.value = _uiState.value.copy(
                        items = revertedItems,
                        errorMessage = mapErrorMessage(error, "Failed to update status")
                    )
                }
        }
    }
}