package com.oaknroast.frontend.model.UserDTOs

import com.oaknroast.frontend.model.AccountStatus
import com.oaknroast.frontend.model.AuthDTOs.UserRole


data class UpdateUserRequest(
    val fullName: String?,
    val email: String?,
    val role: UserRole,
    val status: AccountStatus?
)