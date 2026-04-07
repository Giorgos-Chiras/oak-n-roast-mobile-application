package com.oaknroast.frontend.viewmodel.user


import com.oaknroast.frontend.model.UserDTOs.UserResponse

data class UsersManagementUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val users: List<UserResponse> = emptyList(),
    val searchPhoneQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)