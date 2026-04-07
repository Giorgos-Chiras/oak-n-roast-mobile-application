package com.oaknroast.frontend.model.UserDTOs

data class UserResponse(
    val id: Long,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: String,
    val status: String
)