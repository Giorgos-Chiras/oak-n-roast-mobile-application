package com.oaknroast.frontend.model.AuthDTOs

data class UserDto(
    val id: Long,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: String,
    val status: String
)