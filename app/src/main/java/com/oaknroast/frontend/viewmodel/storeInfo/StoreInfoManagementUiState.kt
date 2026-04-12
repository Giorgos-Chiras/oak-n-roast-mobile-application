package com.oaknroast.frontend.viewmodel.storeInfo

import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO

data class StoreInfoManagementUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val storeInfo: StoreInfoDTO? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)