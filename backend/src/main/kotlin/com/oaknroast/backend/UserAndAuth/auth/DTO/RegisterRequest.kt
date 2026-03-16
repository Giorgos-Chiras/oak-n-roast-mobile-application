package com.oaknroast.backend.UserAndAuth.auth.DTO

data class RegisterRequest(
    val phoneNumber: String,
    val username: String,
    val email: String
)