package com.oaknroast.frontend.viewmodel.user

import com.oaknroast.frontend.model.UserDTOs.UserResponse

data class AccountSettingsUiState(
    val user: UserResponse? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)