package com.oaknroast.backend.auth.DTO

data class RegisterRequest(
    val phoneNumber: String,
    val username: String,
    val email: String
)