package com.oaknroast.backend.auth.DTO

data class AuthResponse(
    val token: String,
    val user: AuthUserDto
)

data class AuthUserDto(
    val id: Long,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: String,
    val status: String
)