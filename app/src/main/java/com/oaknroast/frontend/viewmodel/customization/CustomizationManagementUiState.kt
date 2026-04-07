package com.oaknroast.frontend.viewmodel.customization

import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO


data class CustomizationsManagementUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val items: List<CustomizationDTO> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)