package com.oaknroast.frontend.model.UserDTOs

import androidx.compose.ui.semantics.Role
import com.oaknroast.frontend.model.AccountStatus


data class UpdateUserRequest(
    val fullName: String?,
    val email: String?,
    val role: Role?,
    val status: AccountStatus?
)