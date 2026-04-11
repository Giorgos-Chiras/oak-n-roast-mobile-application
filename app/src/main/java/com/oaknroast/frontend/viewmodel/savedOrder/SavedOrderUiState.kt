package com.oaknroast.frontend.viewmodel.savedOrder

import com.oaknroast.frontend.model.SavedOrderDTOs.SavedOrderDto

data class SavedOrdersUiState(
    val savedOrders: List<SavedOrderDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val isReordering: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val hasActiveOrder: Boolean = false,
    val showReorderSuccessDialog: Boolean = false,
    val reorderSuccessMessage: String = "Order reordered successfully."
)