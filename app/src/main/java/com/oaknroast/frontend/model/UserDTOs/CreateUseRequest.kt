package com.oaknroast.frontend.model.UserDTOs

import androidx.compose.ui.semantics.Role


data class CreateUserRequest(
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: Role? = null
)