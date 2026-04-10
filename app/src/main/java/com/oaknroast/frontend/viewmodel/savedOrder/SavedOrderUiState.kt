package com.oaknroast.frontend.viewmodel.savedOrder

import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto

data class SavedOrdersUiState(
    val isLoading: Boolean = false,
    val savedOrders: List<SavedOrderDto> = emptyList(),
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val isReordering: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)