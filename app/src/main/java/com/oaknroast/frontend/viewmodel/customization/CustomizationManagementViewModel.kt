package com.oaknroast.frontend.viewmodel.customization


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationCreateDTO
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationUpdateDTO
import com.oaknroast.frontend.repository.CustomizationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class CustomizationsManagementViewModel(
    private val repository: CustomizationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomizationsManagementUiState())
    val uiState: StateFlow<CustomizationsManagementUiState> = _uiState.asStateFlow()

    init {
        loadCustomizations()
    }

    fun loadCustomizations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getAllCustomizations()
                .onSuccess { items ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        items = items
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load customizations"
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

    fun createCustomization(
        name: String,
        price: String,
        type: String
    ) {
        val parsedPrice = price.toDoubleOrNull()
        if (name.isBlank() || parsedPrice == null || type.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please fill all fields correctly"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            val dto = CustomizationCreateDTO(
                name = name.trim(),
                price = parsedPrice,
                type = type
            )

            repository.addCustomization(dto)
                .onSuccess { createdItem ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        items = listOf(createdItem) + _uiState.value.items,
                        successMessage = "Customization created successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to create customization"
                    )
                }
        }
    }

    fun updateCustomization(
        original: CustomizationDTO,
        name: String,
        price: String,
        type: String
    ) {
        val parsedPrice = price.toDoubleOrNull()

        val dto = CustomizationUpdateDTO(
            name = name.trim().ifBlank { original.name },
            price = parsedPrice ?: original.price,
            type = type.ifBlank { original.type }
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updateCustomizationById(original.id!!, dto)
                .onSuccess { updatedItem ->
                    val updatedItems = _uiState.value.items.map { item ->
                        if (item.id == updatedItem.id) updatedItem else item
                    }

                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        items = updatedItems,
                        successMessage = "Customization updated successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to update customization"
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
            repository.updateCustomizationActiveStatus(id)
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
                        errorMessage = error.message ?: "Failed to update status"
                    )
                }
        }
    }

    fun deleteCustomization(id: Long?) {
        if (id == null) return

        val currentItems = _uiState.value.items
        val updatedItems = currentItems.filterNot { it.id == id }

        _uiState.value = _uiState.value.copy(
            items = updatedItems,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            repository.deleteCustomization(id)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Customization deleted successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        items = currentItems,
                        errorMessage = error.message ?: "Failed to delete customization"
                    )
                }
        }
    }
}