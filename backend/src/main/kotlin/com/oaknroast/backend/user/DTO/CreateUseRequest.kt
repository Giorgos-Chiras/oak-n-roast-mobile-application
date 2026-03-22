package com.oaknroast.backend.user.DTO

import com.oaknroast.backend.user.enums.Role

data class CreateUserRequest(
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: Role? = null
)